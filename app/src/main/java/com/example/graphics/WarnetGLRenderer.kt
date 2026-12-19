package com.example.graphics

import android.content.Context
import android.opengl.GLES30
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import com.example.model.CameraMode
import com.example.model.GameUiState
import com.example.model.RenderMetrics
import com.example.model.WeatherType
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

class WarnetGLRenderer(
    private val appContext: Context,
    private val stateProvider: () -> GameUiState,
    private val onMetrics: (RenderMetrics) -> Unit
) : GLSurfaceView.Renderer {

    private lateinit var pbrShader: ShaderProgram
    private lateinit var skyShader: ShaderProgram
    private lateinit var boxMesh: GlMesh
    private lateinit var sphereMesh: GlMesh
    private lateinit var capsuleMesh: GlMesh
    private lateinit var cylinderMesh: GlMesh
    private lateinit var coneMesh: GlMesh
    private lateinit var diamondMesh: GlMesh
    private lateinit var skyMesh: GlMesh
    private lateinit var drawer: WarnetSceneDrawer
    private lateinit var charRenderer: CharacterRenderer

    private val projMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val viewProjMatrix = FloatArray(16)
    private val viewNoTrans = FloatArray(16)
    private val viewProjNoTrans = FloatArray(16)

    private var startTimeNs = System.nanoTime()
    private var frameCounter = 0
    private var lastFpsTimeMs = System.currentTimeMillis()
    private var currentFps = 60

    private val pointPos = FloatArray(6 * 3)
    private val pointCol = FloatArray(6 * 3)
    private val pointRad = FloatArray(6)

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES30.glEnable(GLES30.GL_DEPTH_TEST)
        GLES30.glEnable(GLES30.GL_BLEND)
        GLES30.glBlendFunc(GLES30.GL_SRC_ALPHA, GLES30.GL_ONE_MINUS_SRC_ALPHA)
        GLES30.glClearColor(0.043f, 0.059f, 0.102f, 1f)

        pbrShader = ShaderLibrary.createPbrProgram()
        skyShader = ShaderLibrary.createSkyProgram()
        boxMesh = MeshBuilder.createUnitBox()
        sphereMesh = MeshBuilder.createSphere(10, 14)
        capsuleMesh = MeshBuilder.createCapsule(4, 12)
        cylinderMesh = MeshBuilder.createCylinder(14)
        coneMesh = MeshBuilder.createCone(12)
        diamondMesh = MeshBuilder.createDiamond()
        skyMesh = MeshBuilder.createSkyDome()
        val textures = TextureAtlas(appContext)
        drawer = WarnetSceneDrawer(pbrShader, boxMesh, cylinderMesh, coneMesh, diamondMesh, textures)
        charRenderer = CharacterRenderer(pbrShader, boxMesh, sphereMesh, capsuleMesh, cylinderMesh, diamondMesh)
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES30.glViewport(0, 0, width, height)
        val aspect = width.toFloat() / height.coerceAtLeast(1).toFloat()
        Matrix.perspectiveM(projMatrix, 0, 58f, aspect, 0.1f, 160f)
    }

    override fun onDrawFrame(gl: GL10?) {
        val state = stateProvider()
        val time = ((System.nanoTime() - startTimeNs) / 1_000_000_000.0).toFloat()
        val p = state.player

        // Smooth camera position (First-Person or Third-Person orbit)
        val (fx, fz) = VecMath.forwardXZ(p.yawDeg)
        val pitchRad = VecMath.degToRad(p.pitchDeg)
        val lookX = fx * cos(pitchRad)
        val lookY = sin(pitchRad)
        val lookZ = fz * cos(pitchRad)

        val camX: Float
        val camY: Float
        val camZ: Float
        val tgtX: Float
        val tgtY: Float
        val tgtZ: Float

        if (state.cameraMode == CameraMode.FIRST_PERSON) {
            camX = p.x
            camY = p.y + 1.56f
            camZ = p.z
            tgtX = camX + lookX * 5f
            tgtY = camY + lookY * 5f
            tgtZ = camZ + lookZ * 5f
        } else {
            val dist = 4.6f
            camX = (p.x - lookX * dist).coerceIn(-22f, 22f)
            camY = (p.y + 2.55f - lookY * 2.2f).coerceIn(1.1f, 8.5f)
            camZ = (p.z - lookZ * dist).coerceIn(-5.2f, 26f)
            tgtX = p.x + fx * 1.6f
            tgtY = p.y + 1.35f
            tgtZ = p.z + fz * 1.6f
        }

        Matrix.setLookAtM(viewMatrix, 0, camX, camY, camZ, tgtX, tgtY, tgtZ, 0f, 1f, 0f)
        Matrix.multiplyMM(viewProjMatrix, 0, projMatrix, 0, viewMatrix, 0)

        // Compute dynamic day / sunset / night atmosphere
        val hr = state.timeOfDayHours
        val sunAngle = ((hr - 6f) / 12f) * PI.toFloat()
        val sunHeight = sin(sunAngle)
        val nightFactor = (1f - ((sunHeight + 0.15f) / 0.65f)).coerceIn(0f, 1f)
        val sunsetFactor = (1f - abs(sunHeight - 0.12f) / 0.38f).coerceIn(0f, 1f) * (1f - nightFactor * 0.6f)
        val rainDim = if (state.weather == WeatherType.RAIN) 0.62f else 1f

        val sunDirX = -cos(sunAngle) * 0.7f
        val sunDirY = -if (sunHeight > -0.1f) sunHeight.coerceAtLeast(0.18f) else 0.55f
        val sunDirZ = -0.55f

        val sunR = lerp(1.0f, 0.25f, nightFactor) * lerp(1f, 1.1f, sunsetFactor) * rainDim
        val sunG = lerp(0.95f, 0.35f, nightFactor) * lerp(1f, 0.58f, sunsetFactor) * rainDim
        val sunB = lerp(0.88f, 0.68f, nightFactor) * lerp(1f, 0.32f, sunsetFactor) * rainDim

        val zenR = lerp(0.18f, 0.03f, nightFactor) * rainDim
        val zenG = lerp(0.45f, 0.05f, nightFactor) * rainDim
        val zenB = lerp(0.86f, 0.12f, nightFactor) * rainDim

        val horR = lerp(0.58f, 0.06f, nightFactor) * lerp(1f, 1.45f, sunsetFactor) * rainDim
        val horG = lerp(0.76f, 0.09f, nightFactor) * lerp(1f, 0.70f, sunsetFactor) * rainDim
        val horB = lerp(0.96f, 0.20f, nightFactor) * lerp(1f, 0.42f, sunsetFactor) * rainDim

        GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT or GLES30.GL_DEPTH_BUFFER_BIT)

        // 1. Setup PBR lighting uniforms
        pbrShader.use()
        pbrShader.setMat4("uViewProj", viewProjMatrix)
        pbrShader.setVec3("uCameraPos", camX, camY, camZ)
        pbrShader.setFloat("uTime", time)
        pbrShader.setVec3("uSunDir", sunDirX, sunDirY, sunDirZ)
        pbrShader.setVec3("uSunColor", sunR, sunG, sunB)
        pbrShader.setVec3("uAmbientSky", lerp(0.45f, 0.16f, nightFactor), lerp(0.52f, 0.20f, nightFactor), lerp(0.68f, 0.36f, nightFactor))
        pbrShader.setVec3("uAmbientGround", lerp(0.22f, 0.08f, nightFactor), lerp(0.22f, 0.09f, nightFactor), lerp(0.25f, 0.14f, nightFactor))
        pbrShader.setVec3("uFogColor", horR * 0.78f, horG * 0.78f, horB * 0.85f)
        pbrShader.setFloat("uFogDensity", if (state.weather == WeatherType.RAIN) 0.032f else 0.017f)
        pbrShader.setInt("uEnableFog", if (state.settings.fogEnabled) 1 else 0)
        pbrShader.setInt("uEnableBloom", if (state.settings.bloomGlowEnabled) 1 else 0)
        pbrShader.setInt("uEnableDynamicLights", if (state.settings.dynamicLightingEnabled) 1 else 0)

        // Dynamic Point Lights (warm ceiling LEDs, steel-blue PC row, amber signage, warkop, streetlamp)
        val powerMul = if (state.electricityOn) 1f else 0.04f
        setPointLight(0, -2.5f, 3.1f, -2.0f, 1.0f * powerMul, 0.90f * powerMul, 0.76f * powerMul, 11f)
        setPointLight(1, 2.5f, 3.1f, -2.0f, 0.28f * powerMul, 0.72f * powerMul, 1.0f * powerMul, 11f)
        setPointLight(2, 0f, 2.9f, 2.6f, 0.98f * powerMul, 0.65f * powerMul, 0.16f * powerMul, 10f)
        setPointLight(3, 0f, 4.1f, 5.4f, 0.96f * powerMul, 0.68f * powerMul, 0.22f * powerMul, 12f)
        setPointLight(4, -12.5f, 2.5f, 4.6f, 1.0f, 0.70f, 0.26f, 11f)
        setPointLight(5, 7.8f, 4.0f, 8.6f, 1.0f * (0.25f + nightFactor), 0.78f * (0.25f + nightFactor), 0.42f * (0.25f + nightFactor), 14f)

        val ptLocPos = pbrShader.loc("uPointPos")
        val ptLocCol = pbrShader.loc("uPointColor")
        val ptLocRad = pbrShader.loc("uPointRadius")
        if (ptLocPos >= 0) GLES30.glUniform3fv(ptLocPos, 6, pointPos, 0)
        if (ptLocCol >= 0) GLES30.glUniform3fv(ptLocCol, 6, pointCol, 0)
        if (ptLocRad >= 0) GLES30.glUniform1fv(ptLocRad, 6, pointRad, 0)
        pbrShader.setInt("uPointCount", 6)

        // 2. Draw World, Interior, NPCs & Player
        drawer.beginFrame()
        drawer.drawIndonesianNeighborhood(state, time, nightFactor)
        drawer.drawWarnetInteriorAndShell(state, time, nightFactor)

        // Draw stylized 3D Staff NPCs inside warnet
        for (st in state.staff) {
            if (!st.active) continue
            charRenderer.drawCharacter(
                x = st.x, y = 0f, z = st.z,
                yawDeg = 0f,
                outfit = charRenderer.outfitForStaff(st.role),
                walkPhase = 0f,
                sitting = false,
                time = time,
                badgeHex = st.role.colorHex
            )
        }

        // Draw stylized 3D 12-type Customer NPCs
        for (npc in state.npcs) {
            val isSitting = npc.state == com.example.model.NpcState.SIT || npc.state == com.example.model.NpcState.PLAY_COMPUTER
            val isAngry = npc.state == com.example.model.NpcState.REACT_ANGRY
            val isHappy = npc.state == com.example.model.NpcState.REACT_HAPPY || npc.state == com.example.model.NpcState.PAY
            val moodColor = when {
                isAngry -> 0xFFFB7185L
                isHappy -> 0xFF34D399L
                npc.state == com.example.model.NpcState.PLAY_COMPUTER -> 0xFF22D3EEL
                else -> null
            }
            charRenderer.drawCharacter(
                x = npc.x, y = npc.y, z = npc.z,
                yawDeg = npc.yawDeg,
                outfit = charRenderer.outfitForNpc(npc.type, angry = isAngry, happy = isHappy),
                walkPhase = npc.walkPhase,
                sitting = isSitting,
                time = time + npc.id,
                badgeHex = moodColor
            )
        }

        // Draw stylized 3D Player Avatar in Third-Person mode
        if (state.cameraMode == CameraMode.THIRD_PERSON) {
            charRenderer.drawCharacter(
                x = p.x, y = p.y, z = p.z,
                yawDeg = p.yawDeg,
                outfit = charRenderer.playerOutfit(),
                walkPhase = p.walkPhase,
                sitting = false,
                time = time
            )
        }

        // Rain particles if raining
        if (state.weather == WeatherType.RAIN) {
            drawer.drawRainStreaks(p.x, p.z, time)
        }

        // 3. Draw Skybox Dome last with LEQUAL depth function
        GLES30.glDepthFunc(GLES30.GL_LEQUAL)
        skyShader.use()
        System.arraycopy(viewMatrix, 0, viewNoTrans, 0, 16)
        viewNoTrans[12] = 0f; viewNoTrans[13] = 0f; viewNoTrans[14] = 0f
        Matrix.multiplyMM(viewProjNoTrans, 0, projMatrix, 0, viewNoTrans, 0)
        skyShader.setMat4("uViewProjNoTrans", viewProjNoTrans)
        skyShader.setVec3("uZenithColor", zenR, zenG, zenB)
        skyShader.setVec3("uHorizonColor", horR, horG, horB)
        skyShader.setVec3("uSunDir", sunDirX, sunDirY, sunDirZ)
        skyShader.setVec3("uSunColor", sunR, sunG, sunB)
        skyShader.setFloat("uNightFactor", nightFactor)
        skyShader.setFloat("uTime", time)
        skyMesh.draw()
        GLES30.glDepthFunc(GLES30.GL_LESS)

        // Metrics tracking
        frameCounter++
        val now = System.currentTimeMillis()
        if (now - lastFpsTimeMs >= 500) {
            currentFps = ((frameCounter * 1000f) / (now - lastFpsTimeMs).coerceAtLeast(1)).toInt().coerceIn(1, 120)
            frameCounter = 0
            lastFpsTimeMs = now
            onMetrics(
                RenderMetrics(
                    fps = currentFps,
                    drawCalls = drawer.drawCalls + 1,
                    npcCount = state.npcs.size,
                    activeLights = if (state.settings.dynamicLightingEnabled) 7 else 1
                )
            )
        }
    }

    private fun setPointLight(idx: Int, x: Float, y: Float, z: Float, r: Float, g: Float, b: Float, radius: Float) {
        val o = idx * 3
        pointPos[o] = x; pointPos[o + 1] = y; pointPos[o + 2] = z
        pointCol[o] = r; pointCol[o + 1] = g; pointCol[o + 2] = b
        pointRad[idx] = radius
    }

    private fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t.coerceIn(0f, 1f)
}
