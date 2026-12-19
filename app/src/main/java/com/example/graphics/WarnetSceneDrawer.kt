package com.example.graphics

import android.opengl.GLES30
import com.example.model.*
import kotlin.math.sin

class WarnetSceneDrawer(
    private val shader: ShaderProgram,
    private val box: GlMesh,
    private val cylinder: GlMesh,
    private val cone: GlMesh,
    private val diamond: GlMesh,
    private val textures: TextureAtlas
) {
    private val model = FloatArray(16)
    var drawCalls = 0
        private set

    fun beginFrame() {
        drawCalls = 0
    }

    private fun drawMesh(
        mesh: GlMesh,
        tx: Float, ty: Float, tz: Float,
        sx: Float, sy: Float, sz: Float,
        r: Float, g: Float, b: Float, a: Float = 1f,
        rotY: Float = 0f, rotX: Float = 0f, rotZ: Float = 0f,
        metallic: Float = 0.08f,
        roughness: Float = 0.58f,
        er: Float = 0f, eg: Float = 0f, eb: Float = 0f,
        pattern: Int = ShaderLibrary.PATTERN_SOLID,
        texId: Int = 0,
        uvX: Float = 1f,
        uvY: Float = 1f,
        texEmissive: Float = 0f
    ) {
        VecMath.setModelTRS(model, tx, ty, tz, rotY, rotX, rotZ, sx, sy, sz)
        shader.setMat4("uModel", model)
        shader.setVec4("uBaseColor", r, g, b, a)
        shader.setFloat("uMetallic", metallic)
        shader.setFloat("uRoughness", roughness)
        shader.setVec3("uEmissive", er, eg, eb)
        shader.setInt("uPattern", pattern)
        if (texId != 0) {
            GLES30.glActiveTexture(GLES30.GL_TEXTURE0)
            GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, texId)
            shader.setInt("uAlbedoTex", 0)
            shader.setInt("uUseTexture", 1)
            shader.setVec2("uUvScale", uvX, uvY)
            shader.setFloat("uTexEmissive", texEmissive)
        } else {
            shader.setInt("uUseTexture", 0)
        }
        mesh.draw()
        drawCalls++
    }

    private fun drawHexBox(
        tx: Float, ty: Float, tz: Float,
        sx: Float, sy: Float, sz: Float,
        hex: Long,
        rotY: Float = 0f, rotX: Float = 0f, rotZ: Float = 0f,
        metallic: Float = 0.08f,
        roughness: Float = 0.55f,
        emissiveScale: Float = 0f,
        pattern: Int = ShaderLibrary.PATTERN_SOLID,
        alpha: Float = 1f
    ) {
        val r = ((hex shr 16) and 0xFF) / 255f
        val g = ((hex shr 8) and 0xFF) / 255f
        val b = (hex and 0xFF) / 255f
        drawMesh(
            box, tx, ty, tz, sx, sy, sz, r, g, b, alpha,
            rotY, rotX, rotZ, metallic, roughness,
            r * emissiveScale, g * emissiveScale, b * emissiveScale, pattern
        )
    }

    private fun hexRgb(hex: Long): Triple<Float, Float, Float> = Triple(
        ((hex shr 16) and 0xFF) / 255f,
        ((hex shr 8) and 0xFF) / 255f,
        (hex and 0xFF) / 255f
    )

    fun drawWarnetInteriorAndShell(state: GameUiState, time: Float, nightFactor: Float) {
        val powerOn = state.electricityOn
        val ledGlow = if (powerOn) 0.92f else 0.05f

        // Real textured slate ceramic floor
        drawMesh(
            box, 0f, -0.05f, -0.5f, 12.2f, 0.1f, 10.2f,
            0.95f, 0.96f, 0.98f, metallic = 0.18f, roughness = 0.28f,
            texId = textures.floorTileTex, uvX = 5f, uvY = 4f
        )

        // Floor cable runners under both PC rows
        drawMesh(box, 0f, 0.01f, -4.15f, 9.6f, 0.025f, 0.2f, 0.08f, 0.09f, 0.12f, roughness = 0.7f)
        drawMesh(box, 0f, 0.01f, 0.05f, 9.6f, 0.025f, 0.2f, 0.08f, 0.09f, 0.12f, roughness = 0.7f)

        // Real textured Indonesian brick back wall
        drawMesh(
            box, 0f, 1.8f, -5.6f, 12.4f, 3.6f, 0.26f,
            0.92f, 0.88f, 0.86f, roughness = 0.86f,
            texId = textures.brickWallTex, uvX = 4f, uvY = 1.6f
        )
        // Side concrete walls
        drawMesh(box, -6.1f, 1.8f, -0.5f, 0.26f, 3.6f, 10.4f, 0.16f, 0.18f, 0.23f, roughness = 0.76f)
        drawMesh(box, 6.1f, 1.8f, -0.5f, 0.26f, 3.6f, 10.4f, 0.16f, 0.18f, 0.23f, roughness = 0.76f)

        // Baseboard trims
        drawMesh(box, 0f, 0.1f, -5.45f, 12.0f, 0.2f, 0.06f, 0.08f, 0.09f, 0.12f)
        drawMesh(box, -5.94f, 0.1f, -0.5f, 0.06f, 0.2f, 10.0f, 0.08f, 0.09f, 0.12f)
        drawMesh(box, 5.94f, 0.1f, -0.5f, 0.06f, 0.2f, 10.0f, 0.08f, 0.09f, 0.12f)

        // Framed real esports championship posters along back wall
        drawFramedPoster(tx = -3.4f, ty = 2.05f, tz = -5.43f, rotY = 0f, glow = ledGlow)
        drawFramedPoster(tx = 3.4f, ty = 2.05f, tz = -5.43f, rotY = 0f, glow = ledGlow)
        drawFramedPoster(tx = 0f, ty = 2.05f, tz = -5.43f, rotY = 0f, glow = ledGlow)

        // Restrained warm-amber & ice-blue architectural cove strips (no harsh rainbow!)
        drawMesh(box, 0f, 3.36f, -5.42f, 11.4f, 0.05f, 0.05f, 0.96f, 0.65f, 0.12f, er = 0.85f * ledGlow, eg = 0.54f * ledGlow, eb = 0.08f * ledGlow)
        drawMesh(box, -5.92f, 3.36f, -0.5f, 0.05f, 0.05f, 9.8f, 0.22f, 0.74f, 0.97f, er = 0.18f * ledGlow, eg = 0.62f * ledGlow, eb = 0.88f * ledGlow)
        drawMesh(box, 5.92f, 3.36f, -0.5f, 0.05f, 0.05f, 9.8f, 0.22f, 0.74f, 0.97f, er = 0.18f * ledGlow, eg = 0.62f * ledGlow, eb = 0.88f * ledGlow)

        // Dark acoustic ceiling + roof parapet
        drawMesh(box, 0f, 3.68f, -0.5f, 12.6f, 0.22f, 10.8f, 0.11f, 0.13f, 0.17f, roughness = 0.82f)
        drawMesh(box, 0f, 3.92f, 4.75f, 12.6f, 0.36f, 0.3f, 0.15f, 0.18f, 0.23f, roughness = 0.6f)

        // Crisp Textured WARNET LIFE Signboard above storefront!
        drawMesh(box, 0f, 4.28f, 4.90f, 5.8f, 1.15f, 0.18f, 0.07f, 0.09f, 0.12f, metallic = 0.55f, roughness = 0.3f)
        drawMesh(
            box, 0f, 4.28f, 5.01f, 5.6f, 1.04f, 0.03f,
            1f, 1f, 1f, texId = textures.signWarnetTex,
            texEmissive = if (powerOn) (0.55f + nightFactor * 0.45f) else 0.04f
        )

        // Ceiling linear LED panels
        for (px in listOf(-3.2f, 0f, 3.2f)) {
            for (pz in listOf(-2.8f, 1.4f)) {
                drawMesh(box, px, 3.55f, pz, 1.65f, 0.05f, 0.3f, 0.95f, 0.95f, 0.98f, er = 0.8f * ledGlow, eg = 0.82f * ledGlow, eb = 0.88f * ledGlow)
            }
        }

        // Spinning ceiling fan
        val fanAngle = if (powerOn) time * 185f else 15f
        drawMesh(cylinder, 0f, 3.4f, -1.8f, 0.08f, 0.35f, 0.08f, 0.2f, 0.22f, 0.26f, metallic = 0.7f, roughness = 0.3f)
        drawMesh(cylinder, 0f, 3.22f, -1.8f, 0.36f, 0.12f, 0.36f, 0.12f, 0.14f, 0.18f, metallic = 0.6f, roughness = 0.3f)
        for (i in 0 until 4) {
            drawMesh(box, 0f, 3.22f, -1.8f, 1.45f, 0.03f, 0.16f, 0.28f, 0.30f, 0.36f, rotY = fanAngle + i * 90f, metallic = 0.4f, roughness = 0.4f)
        }

        // Front storefront pillars & doorway
        drawMesh(box, -5.85f, 1.8f, 4.6f, 0.7f, 3.6f, 0.28f, 0.16f, 0.19f, 0.25f)
        drawMesh(box, 5.85f, 1.8f, 4.6f, 0.7f, 3.6f, 0.28f, 0.16f, 0.19f, 0.25f)
        drawMesh(box, -1.45f, 1.8f, 4.6f, 0.22f, 3.6f, 0.26f, 0.12f, 0.14f, 0.19f, metallic = 0.55f, roughness = 0.32f)
        drawMesh(box, 1.45f, 1.8f, 4.6f, 0.22f, 3.6f, 0.26f, 0.12f, 0.14f, 0.19f, metallic = 0.55f, roughness = 0.32f)
        drawMesh(box, -3.65f, 0.45f, 4.6f, 4.1f, 0.9f, 0.26f, 0.20f, 0.23f, 0.28f)
        drawMesh(box, 3.65f, 0.45f, 4.6f, 4.1f, 0.9f, 0.26f, 0.20f, 0.23f, 0.28f)
        drawMesh(box, 0f, 3.1f, 4.6f, 3.1f, 1.0f, 0.26f, 0.16f, 0.19f, 0.25f)

        // Indoor potted plants near doorway
        drawPottedPlant(tx = -2.1f, tz = 3.9f)
        drawPottedPlant(tx = 2.1f, tz = 3.9f)

        // Kasir counter + Snack display
        drawCashierCounter(powerOn, state.internetOn, time)

        // Placed furniture props
        for (item in state.furniture) {
            if (!item.placed) continue
            drawFurnitureProp(item, powerOn, time, nightFactor)
        }

        // Dynamic trash clutter
        val shownTrash = state.trashCount.coerceAtMost(8)
        for (i in 0 until shownTrash) {
            val tx = -3.8f + (i * 1.37f) % 7.5f
            val tz = -2.1f + (i % 3) * 1.9f
            drawMesh(box, tx, 0.05f, tz, 0.18f, 0.09f, 0.14f, if (i % 2 == 0) 0.85f else 0.95f, if (i % 2 == 0) 0.78f else 0.4f, if (i % 2 == 0) 0.62f else 0.22f, rotY = i * 37f)
        }

        // 8 Detailed Gaming PC Stations
        for (slot in state.computers) {
            drawComputerBay(slot, powerOn, state.internetOn, time)
        }

        // Storefront glass panes (drawn after interior geometry)
        drawMesh(box, -3.65f, 2.15f, 4.6f, 4.05f, 2.5f, 0.05f, 0.42f, 0.68f, 0.88f, a = 0.20f, roughness = 0.08f, metallic = 0.12f, pattern = ShaderLibrary.PATTERN_WINDOW)
        drawMesh(box, 3.65f, 2.15f, 4.6f, 4.05f, 2.5f, 0.05f, 0.42f, 0.68f, 0.88f, a = 0.20f, roughness = 0.08f, metallic = 0.12f, pattern = ShaderLibrary.PATTERN_WINDOW)
    }

    private fun drawFramedPoster(tx: Float, ty: Float, tz: Float, rotY: Float, glow: Float) {
        drawMesh(box, tx, ty, tz, 1.04f, 1.36f, 0.06f, 0.08f, 0.09f, 0.12f, rotY = rotY)
        drawMesh(
            box, tx, ty, tz + 0.04f, 0.92f, 1.24f, 0.02f,
            1f, 1f, 1f, rotY = rotY, texId = textures.esportsPosterTex,
            texEmissive = 0.18f * glow
        )
    }

    private fun drawPottedPlant(tx: Float, tz: Float) {
        drawMesh(cylinder, tx, 0.24f, tz, 0.42f, 0.48f, 0.42f, 0.36f, 0.24f, 0.18f, roughness = 0.85f)
        drawMesh(cylinder, tx, 0.56f, tz, 0.10f, 0.45f, 0.10f, 0.26f, 0.18f, 0.12f)
        drawMesh(cone, tx, 0.86f, tz, 0.68f, 0.56f, 0.68f, 0.16f, 0.44f, 0.24f, roughness = 0.8f)
        drawMesh(cone, tx, 1.08f, tz, 0.48f, 0.45f, 0.48f, 0.20f, 0.52f, 0.28f, roughness = 0.8f)
    }

    private fun drawCashierCounter(powerOn: Boolean, netOn: Boolean, time: Float) {
        val cx = -3.8f
        val cz = 2.85f
        drawMesh(box, cx, 0.5f, cz, 2.45f, 1.0f, 0.72f, 0.30f, 0.21f, 0.14f, roughness = 0.52f, pattern = ShaderLibrary.PATTERN_WOOD)
        drawMesh(box, cx, 1.03f, cz, 2.6f, 0.07f, 0.86f, 0.12f, 0.14f, 0.19f, metallic = 0.28f, roughness = 0.28f)
        drawMesh(box, cx, 0.12f, cz + 0.37f, 2.3f, 0.04f, 0.03f, 0.96f, 0.62f, 0.08f, er = if (powerOn) 0.72f else 0f, eg = if (powerOn) 0.45f else 0f, eb = if (powerOn) 0.05f else 0f)
        // Cashier operator monitor
        drawMesh(box, cx - 0.6f, 1.33f, cz - 0.1f, 0.62f, 0.38f, 0.04f, 0.08f, 0.09f, 0.12f, rotY = 180f)
        drawMesh(box, cx - 0.6f, 1.33f, cz - 0.07f, 0.56f, 0.32f, 0.02f, 0.18f, 0.68f, 0.92f, rotY = 180f, pattern = if (powerOn) ShaderLibrary.PATTERN_SCREEN else ShaderLibrary.PATTERN_SOLID)
        drawMesh(box, cx - 0.6f, 1.12f, cz - 0.12f, 0.08f, 0.16f, 0.08f, 0.15f, 0.16f, 0.2f, metallic = 0.6f)
        // Cash register + snack jar props
        drawMesh(box, cx + 0.15f, 1.17f, cz + 0.05f, 0.42f, 0.22f, 0.34f, 0.16f, 0.18f, 0.23f, metallic = 0.32f)
        drawMesh(cylinder, cx + 0.52f, 1.18f, cz + 0.14f, 0.18f, 0.24f, 0.18f, 0.88f, 0.34f, 0.22f, roughness = 0.3f)
        drawMesh(cylinder, cx + 0.52f, 1.31f, cz + 0.14f, 0.16f, 0.05f, 0.16f, 0.96f, 0.72f, 0.12f)
        // Fiber Router with LEDs
        drawMesh(box, cx + 0.88f, 1.12f, cz - 0.1f, 0.32f, 0.08f, 0.22f, 0.09f, 0.11f, 0.15f)
        val blink = if (netOn && sin(time * 8f) > -0.2f) 1f else 0.1f
        drawMesh(box, cx + 0.82f, 1.14f, cz + 0.02f, 0.06f, 0.03f, 0.02f, 0.13f, 0.85f, 0.4f, er = 0f, eg = if (netOn) blink else 0.05f, eb = if (netOn) blink * 0.35f else 0f)
        drawMesh(cylinder, cx + 0.78f, 1.24f, cz - 0.16f, 0.02f, 0.22f, 0.02f, 0.08f, 0.08f, 0.1f)
        drawMesh(cylinder, cx + 0.98f, 1.24f, cz - 0.16f, 0.02f, 0.22f, 0.02f, 0.08f, 0.08f, 0.1f)
    }

    private fun drawComputerBay(slot: ComputerSlot, powerOn: Boolean, netOn: Boolean, time: Float) {
        val sx = slot.x
        val sz = slot.z
        val dir = if (slot.facingYawDeg == 0f) 1f else -1f
        val (ar, ag, ab) = hexRgb(slot.tier.accentHex)

        // Desk top & steel frame
        val deskTopColor = if (slot.installed) Triple(0.17f, 0.14f, 0.12f) else Triple(0.13f, 0.16f, 0.20f)
        drawMesh(box, sx, 0.76f, sz, 1.42f, 0.06f, 0.74f, deskTopColor.first, deskTopColor.second, deskTopColor.third, roughness = 0.46f, pattern = if (slot.installed) ShaderLibrary.PATTERN_WOOD else ShaderLibrary.PATTERN_SOLID)
        drawMesh(box, sx - 0.64f, 0.37f, sz, 0.06f, 0.74f, 0.66f, 0.11f, 0.13f, 0.17f, metallic = 0.7f, roughness = 0.3f)
        drawMesh(box, sx + 0.64f, 0.37f, sz, 0.06f, 0.74f, 0.66f, 0.11f, 0.13f, 0.17f, metallic = 0.7f, roughness = 0.3f)
        // Rear modesty cross-bar
        drawMesh(box, sx, 0.56f, sz - dir * 0.28f, 1.24f, 0.22f, 0.04f, 0.10f, 0.12f, 0.16f, metallic = 0.4f)

        if (!slot.installed) {
            val pulse = 0.35f + 0.28f * sin(time * 2.5f + slot.id)
            drawMesh(box, sx, 0.80f, sz, 0.72f, 0.02f, 0.45f, 0.96f, 0.62f, 0.08f, a = 0.55f, er = 0.65f * pulse, eg = 0.42f * pulse, eb = 0.06f * pulse)
            return
        }

        val activeGlow = if (powerOn && slot.isOn && !slot.isBroken) 1f else 0.05f
        drawMesh(box, sx, 0.75f, sz + dir * 0.37f, 1.36f, 0.025f, 0.02f, ar, ag, ab, er = ar * activeGlow * 0.75f, eg = ag * activeGlow * 0.75f, eb = ab * activeGlow * 0.75f)

        // Gaming Chair
        val chZ = sz + dir * 0.65f
        val (cr, cg, cb) = hexRgb(if (slot.tier == PcTier.RETRO) 0xFF37474FL else slot.tier.accentHex)
        drawMesh(cylinder, sx, 0.08f, chZ, 0.52f, 0.05f, 0.52f, 0.09f, 0.10f, 0.13f, metallic = 0.7f, roughness = 0.3f)
        drawMesh(cylinder, sx, 0.28f, chZ, 0.07f, 0.38f, 0.07f, 0.14f, 0.16f, 0.21f, metallic = 0.8f, roughness = 0.25f)
        drawMesh(box, sx, 0.48f, chZ, 0.50f, 0.09f, 0.48f, 0.11f, 0.12f, 0.16f, roughness = 0.65f)
        drawMesh(box, sx - 0.22f, 0.52f, chZ, 0.07f, 0.08f, 0.44f, cr, cg, cb, roughness = 0.55f)
        drawMesh(box, sx + 0.22f, 0.52f, chZ, 0.07f, 0.08f, 0.44f, cr, cg, cb, roughness = 0.55f)
        drawMesh(box, sx, 0.85f, chZ + dir * 0.2f, 0.46f, 0.70f, 0.08f, 0.12f, 0.13f, 0.17f, rotX = -dir * 8f)
        drawMesh(box, sx, 0.87f, chZ + dir * 0.17f, 0.26f, 0.46f, 0.04f, cr, cg, cb, rotX = -dir * 8f)
        // Neck pillow
        drawMesh(box, sx, 1.15f, chZ + dir * 0.15f, 0.28f, 0.11f, 0.07f, cr * 0.85f, cg * 0.85f, cb * 0.85f)
        // Armrests
        drawMesh(box, sx - 0.26f, 0.65f, chZ + dir * 0.04f, 0.06f, 0.04f, 0.28f, 0.11f, 0.11f, 0.15f)
        drawMesh(box, sx + 0.26f, 0.65f, chZ + dir * 0.04f, 0.06f, 0.04f, 0.28f, 0.11f, 0.11f, 0.15f)

        // Monitor + arm
        val monZ = sz - dir * 0.16f
        val monWidth = when (slot.tier) {
            PcTier.RETRO -> 0.52f
            PcTier.REGULAR -> 0.62f
            PcTier.GAMING_RGB -> 0.74f
            PcTier.ESPORTS_PRO -> 0.84f
        }
        drawMesh(box, sx, 0.84f, monZ, 0.16f, 0.16f, 0.06f, 0.10f, 0.11f, 0.14f, metallic = 0.7f, roughness = 0.3f)
        drawMesh(box, sx, 1.12f, monZ, monWidth, 0.42f, 0.045f, 0.07f, 0.08f, 0.11f, metallic = 0.45f, roughness = 0.32f)
        val occupied = slot.occupiedByNpcId != null
        val screenPattern = if (powerOn && slot.isOn && !slot.isBroken && occupied) ShaderLibrary.PATTERN_SCREEN else ShaderLibrary.PATTERN_SOLID
        val sr: Float; val sg: Float; val sb: Float
        val er: Float; val eg: Float; val eb: Float
        when {
            slot.isBroken -> { sr = 0.15f; sg = 0.25f; sb = 0.95f; er = 0.15f; eg = 0.25f; eb = 0.9f }
            !powerOn || !slot.isOn -> { sr = 0.03f; sg = 0.03f; sb = 0.04f; er = 0f; eg = 0f; eb = 0f }
            occupied -> { sr = ar; sg = ag; sb = ab; er = ar * 0.45f; eg = ag * 0.45f; eb = ab * 0.45f }
            !netOn -> { sr = 0.85f; sg = 0.5f; sb = 0.05f; er = 0.45f; eg = 0.25f; eb = 0f }
            else -> { sr = 0.08f; sg = 0.22f; sb = 0.36f; er = 0.06f; eg = 0.18f; eb = 0.32f }
        }
        drawMesh(box, sx, 1.12f, monZ + dir * 0.025f, monWidth - 0.05f, 0.36f, 0.015f, sr, sg, sb, er = er, eg = eg, eb = eb, pattern = screenPattern)

        // Hanging headset stand on left edge
        drawMesh(cylinder, sx - 0.48f, 0.94f, sz - dir * 0.12f, 0.04f, 0.32f, 0.04f, 0.16f, 0.18f, 0.22f, metallic = 0.6f)
        drawMesh(box, sx - 0.48f, 1.07f, sz - dir * 0.12f, 0.16f, 0.05f, 0.05f, 0.1f, 0.1f, 0.14f)
        drawMesh(box, sx - 0.55f, 0.99f, sz - dir * 0.12f, 0.04f, 0.10f, 0.08f, cr, cg, cb)
        drawMesh(box, sx - 0.41f, 0.99f, sz - dir * 0.12f, 0.04f, 0.10f, 0.08f, cr, cg, cb)

        // PC Tower with dual RGB fans
        val towerX = sx + 0.48f
        val towerZ = sz - dir * 0.08f
        drawMesh(box, towerX, 1.02f, towerZ, 0.22f, 0.46f, 0.42f, 0.09f, 0.10f, 0.13f, metallic = 0.55f, roughness = 0.28f)
        val fanGlow = if (powerOn && slot.isOn && !slot.isBroken) 0.95f else 0f
        drawMesh(cylinder, towerX, 1.13f, towerZ + dir * 0.215f, 0.11f, 0.03f, 0.11f, ar, ag, ab, rotX = 90f, er = ar * fanGlow, eg = ag * fanGlow, eb = ab * fanGlow)
        drawMesh(cylinder, towerX, 0.96f, towerZ + dir * 0.215f, 0.11f, 0.03f, 0.11f, 0.96f, 0.62f, 0.08f, rotX = 90f, er = 0.95f * fanGlow, eg = 0.62f * fanGlow, eb = 0.08f * fanGlow)

        // Keyboard, mousepad & mouse
        val kbZ = sz + dir * 0.17f
        drawMesh(box, sx - 0.08f, 0.80f, kbZ, 0.60f, 0.01f, 0.27f, 0.07f, 0.08f, 0.11f)
        drawMesh(box, sx - 0.16f, 0.815f, kbZ, 0.39f, 0.025f, 0.13f, 0.11f, 0.12f, 0.16f, er = ar * activeGlow * 0.35f, eg = ag * activeGlow * 0.35f, eb = ab * activeGlow * 0.35f)
        drawMesh(box, sx + 0.12f, 0.82f, kbZ, 0.06f, 0.032f, 0.10f, 0.14f, 0.15f, 0.19f, er = ar * activeGlow * 0.4f, eg = ag * activeGlow * 0.4f, eb = ab * activeGlow * 0.4f)

        if (slot.isBroken) {
            val bob = 1.78f + 0.08f * sin(time * 5f)
            drawMesh(diamond, sx, bob, sz, 0.22f, 0.30f, 0.22f, 0.96f, 0.24f, 0.24f, rotY = time * 120f, er = 0.96f, eg = 0.16f, eb = 0.18f)
        }
    }

    private fun drawFurnitureProp(item: FurnitureItem, powerOn: Boolean, time: Float, nightFactor: Float) {
        val x = item.x
        val z = item.z
        val rot = item.rotationDeg
        when (item.type) {
            FurnitureType.AC_SPLIT -> {
                drawMesh(box, x, 2.85f, z, 1.35f, 0.36f, 0.28f, 0.92f, 0.94f, 0.97f, rotY = rot, roughness = 0.32f)
                drawMesh(box, x, 2.74f, z + 0.12f, 1.18f, 0.05f, 0.06f, 0.15f, 0.18f, 0.24f, rotY = rot)
                if (powerOn) drawMesh(box, x + 0.48f, 2.88f, z + 0.145f, 0.07f, 0.03f, 0.02f, 0.13f, 0.85f, 0.4f, rotY = rot, er = 0f, eg = 0.9f, eb = 0.4f)
            }
            FurnitureType.KIPAS_DINDING -> {
                drawMesh(cylinder, x, 2.25f, z, 0.46f, 0.08f, 0.46f, 0.2f, 0.24f, 0.30f, rotY = rot, rotZ = 90f, metallic = 0.5f)
                drawMesh(box, x + 0.08f, 2.25f, z, 0.04f, 0.38f, 0.09f, 0.7f, 0.85f, 0.95f, rotX = if (powerOn) time * 420f else 0f)
            }
            FurnitureType.RAK_MINUMAN -> {
                drawMesh(box, x, 0.95f, z, 0.95f, 1.9f, 0.65f, 0.88f, 0.92f, 0.98f, rotY = rot, metallic = 0.2f, roughness = 0.28f)
                drawMesh(box, x, 0.98f, z + 0.33f, 0.80f, 1.5f, 0.03f, 0.1f, 0.18f, 0.28f, rotY = rot, er = 0.08f, eg = if (powerOn) 0.22f else 0f, eb = if (powerOn) 0.32f else 0f)
                val colors = listOf(0xFFEF4444L, 0xFF22C55EL, 0xFFF59E0BL, 0xFF38BDF8L)
                for (row in 0..2) {
                    for (col in 0..3) {
                        val (br, bg, bb) = hexRgb(colors[(row + col) % colors.size])
                        drawMesh(cylinder, x - 0.26f + col * 0.17f, 0.52f + row * 0.42f, z + 0.24f, 0.09f, 0.24f, 0.09f, br, bg, bb, er = br * 0.2f, eg = bg * 0.2f, eb = bb * 0.2f)
                    }
                }
            }
            FurnitureType.ROUTER_PRO -> {
                drawMesh(box, x, 1.2f, z, 0.5f, 0.12f, 0.32f, 0.10f, 0.12f, 0.18f, rotY = rot, er = 0f, eg = if (powerOn) 0.5f else 0f, eb = if (powerOn) 0.8f else 0f)
                for (dx in listOf(-0.18f, 0f, 0.18f)) {
                    drawMesh(cylinder, x + dx, 1.4f, z - 0.08f, 0.025f, 0.32f, 0.025f, 0.08f, 0.1f, 0.14f)
                }
            }
            FurnitureType.PRINTER_SCAN -> {
                drawMesh(box, x, 0.45f, z, 0.72f, 0.9f, 0.56f, 0.26f, 0.28f, 0.35f, rotY = rot)
                drawMesh(box, x, 1.06f, z, 0.62f, 0.32f, 0.46f, 0.88f, 0.9f, 0.94f, rotY = rot)
                drawMesh(box, x, 1.23f, z, 0.58f, 0.05f, 0.42f, 0.16f, 0.18f, 0.22f, rotY = rot)
            }
            FurnitureType.POSTER_ESPORTS -> {
                drawFramedPoster(tx = x, ty = 1.98f, tz = z, rotY = rot, glow = if (powerOn) 1f else 0.1f)
            }
            FurnitureType.NEON_RGB -> {
                val glow = if (powerOn) 0.85f + 0.25f * nightFactor else 0f
                drawMesh(box, x, 2.2f, z, 0.10f, 1.4f, 0.10f, 0.96f, 0.62f, 0.08f, er = 0.95f * glow, eg = 0.6f * glow, eb = 0.08f * glow)
                drawMesh(box, x + 0.20f, 2.2f, z, 0.10f, 1.4f, 0.10f, 0.22f, 0.74f, 0.97f, er = 0.2f * glow, eg = 0.7f * glow, eb = 0.95f * glow)
            }
            FurnitureType.TEMPAT_SAMPAH -> {
                drawMesh(cylinder, x, 0.36f, z, 0.42f, 0.72f, 0.42f, 0.18f, 0.48f, 0.32f, roughness = 0.48f)
                drawMesh(cylinder, x, 0.74f, z, 0.46f, 0.08f, 0.46f, 0.14f, 0.16f, 0.2f)
            }
            FurnitureType.KURSI_GAMING -> {
                drawMesh(cylinder, x, 0.2f, z, 0.46f, 0.06f, 0.46f, 0.15f, 0.15f, 0.2f, metallic = 0.6f)
                drawMesh(box, x, 0.5f, z, 0.46f, 0.1f, 0.46f, 0.96f, 0.62f, 0.08f)
                drawMesh(box, x, 0.85f, z - 0.18f, 0.42f, 0.62f, 0.1f, 0.12f, 0.13f, 0.17f)
            }
        }
    }

    fun drawIndonesianNeighborhood(state: GameUiState, time: Float, nightFactor: Float) {
        val lampGlow = (nightFactor * 1.15f).coerceIn(0f, 1.2f)

        // Wide ground terrain
        drawMesh(box, 0f, -0.14f, 6f, 110f, 0.14f, 110f, 0.15f, 0.26f, 0.15f, roughness = 0.92f, pattern = ShaderLibrary.PATTERN_GRASS)

        // Concrete sidewalk & curb
        drawMesh(box, 0f, -0.04f, 6.4f, 52f, 0.1f, 3.6f, 0.42f, 0.44f, 0.47f, roughness = 0.8f)

        // Asphalt main road
        drawMesh(box, 0f, -0.08f, 10.6f, 96f, 0.08f, 5.2f, 0.13f, 0.14f, 0.17f, roughness = if (state.weather == WeatherType.RAIN) 0.24f else 0.72f, pattern = ShaderLibrary.PATTERN_ASPHALT)
        for (i in -14..14) {
            drawMesh(box, i * 3.1f, -0.03f, 10.6f, 1.4f, 0.02f, 0.14f, 0.92f, 0.82f, 0.30f)
        }
        drawMesh(box, 0f, -0.04f, 14.3f, 52f, 0.1f, 2.2f, 0.40f, 0.42f, 0.46f, roughness = 0.8f)

        // 1. Warkop Barokah + Gerobak food cart
        drawWarkop(-12.5f, 0.5f, lampGlow)
        drawGerobak(-8.3f, 4.9f, lampGlow)

        // Parked motorcycle right outside Warnet terrace
        drawParkedScooter(3.8f, 5.6f, 0xFF38BDF8L)

        // 2. SMA Harapan Jaya
        drawSchool(14.5f, -2.5f, time)

        // 3. Gang Melati & Rumah Warga
        drawHouse(-14.0f, 19.5f, 0xFFE6CCB2L, 0xFFB24938L, lampGlow)
        drawHouse(-8.5f, 19.5f, 0xFFD0E6D4L, 0xFF8C3B2BL, lampGlow)

        // 4. Bengkel Jaya Motor
        drawShopBuilding(-1.8f, 19.2f, 6.2f, 0xFF28303DL, textures.signBengkelTex, lampGlow)

        // 5. Toko PC Pro
        drawShopBuilding(5.8f, 19.2f, 5.6f, 0xFF1F2B38L, textures.signTokoPcTex, lampGlow)

        // 6. Lapangan Basket
        drawBasketballCourt(14.8f, 19.2f)

        // Tropical trees
        val treePositions = listOf(
            -6.8f to 5.8f, 6.9f to 5.8f, -19.5f to 6.2f, 22.0f to 6.0f,
            -18.8f to 15.0f, 21.5f to 15.0f, -9.2f to -4.5f
        )
        for ((tx, tz) in treePositions) {
            drawTree(tx, tz)
        }

        // Streetlamps + utility poles with overhead cables
        val lampXs = listOf(-16f, -7.8f, 7.8f, 16.5f)
        for (lx in lampXs) {
            drawStreetLamp(lx, 7.6f, lampGlow)
        }
        drawMesh(box, 0f, 4.18f, 7.6f, 33f, 0.03f, 0.03f, 0.08f, 0.09f, 0.11f)
        drawMesh(box, 0f, 3.92f, 7.6f, 33f, 0.025f, 0.025f, 0.08f, 0.09f, 0.11f)

        // Moving traffic
        for (v in state.vehicles) {
            drawVehicle(v, nightFactor)
        }
    }

    private fun drawGerobak(x: Float, z: Float, glow: Float) {
        drawHexBox(x, 0.65f, z, 1.5f, 0.95f, 0.72f, 0xFF5D4037L, pattern = ShaderLibrary.PATTERN_WOOD)
        drawHexBox(x, 1.38f, z, 1.4f, 0.56f, 0.64f, 0xFFCBD5E1L, alpha = 0.4f)
        drawHexBox(x, 1.72f, z, 1.7f, 0.12f, 0.95f, 0xFFB45309L)
        drawMesh(cylinder, x - 0.5f, 0.28f, z + 0.4f, 0.52f, 0.08f, 0.52f, 0.12f, 0.12f, 0.14f, rotX = 90f)
        drawMesh(cylinder, x + 0.5f, 0.28f, z + 0.4f, 0.52f, 0.08f, 0.52f, 0.12f, 0.12f, 0.14f, rotX = 90f)
        drawMesh(box, x, 1.58f, z, 0.14f, 0.14f, 0.14f, 1f, 0.9f, 0.6f, er = 0.9f * (0.4f + glow), eg = 0.7f * (0.4f + glow), eb = 0.3f)
    }

    private fun drawParkedScooter(x: Float, z: Float, colorHex: Long) {
        val (r, g, b) = hexRgb(colorHex)
        drawMesh(box, x, 0.46f, z, 0.44f, 0.40f, 1.38f, r, g, b, rotY = 72f, metallic = 0.38f, roughness = 0.28f)
        drawMesh(box, x + 0.36f, 0.84f, z + 0.12f, 0.56f, 0.10f, 0.12f, 0.14f, 0.16f, 0.20f, rotY = 72f)
        drawMesh(cylinder, x - 0.45f, 0.24f, z - 0.14f, 0.42f, 0.14f, 0.42f, 0.08f, 0.09f, 0.10f, rotY = 72f, rotX = 90f)
        drawMesh(cylinder, x + 0.45f, 0.24f, z + 0.14f, 0.42f, 0.14f, 0.42f, 0.08f, 0.09f, 0.10f, rotY = 72f, rotX = 90f)
    }

    private fun drawWarkop(x: Float, z: Float, glow: Float) {
        drawMesh(box, x, 1.55f, z, 7.2f, 3.1f, 6.4f, 0.85f, 0.76f, 0.68f, roughness = 0.85f, texId = textures.brickWallTex, uvX = 2.5f, uvY = 1.4f)
        drawHexBox(x, 2.55f, z + 3.6f, 7.6f, 0.2f, 1.9f, 0xFFD97706L, rotX = 14f)
        drawHexBox(x, 0.52f, z + 3.35f, 4.6f, 1.0f, 0.7f, 0xFF4E342EL, pattern = ShaderLibrary.PATTERN_WOOD)
        // Textured WARKOP BAROKAH sign
        drawMesh(box, x, 3.45f, z + 3.28f, 5.2f, 0.95f, 0.08f, 1f, 1f, 1f, texId = textures.signWarkopTex, texEmissive = 0.35f + glow * 0.5f)
        drawMesh(box, x, 2.15f, z + 4.1f, 0.20f, 0.20f, 0.20f, 1f, 0.88f, 0.55f, er = 1f, eg = 0.75f, eb = 0.3f)
        for (sx in listOf(-1.6f, -0.5f, 0.5f, 1.6f)) {
            drawMesh(cylinder, x + sx, 0.35f, z + 4.0f, 0.34f, 0.7f, 0.34f, 0.36f, 0.24f, 0.16f)
        }
    }

    private fun drawSchool(x: Float, z: Float, time: Float) {
        drawHexBox(x, 3.2f, z, 11.2f, 6.4f, 8.2f, 0xFFDCE7F2L, roughness = 0.78f)
        drawHexBox(x, 6.75f, z, 12.0f, 0.75f, 8.9f, 0xFF1E3A5FL)
        drawHexBox(x, 1.55f, z + 4.16f, 11.0f, 0.25f, 0.16f, 0xFF1E3A5FL)
        // Textured school sign
        drawMesh(box, x, 4.95f, z + 4.2f, 6.4f, 1.15f, 0.08f, 1f, 1f, 1f, texId = textures.signSchoolTex, texEmissive = 0.15f)
        for (row in 0..1) {
            for (col in -2..2) {
                drawHexBox(x + col * 2.0f, 2.0f + row * 2.2f, z + 4.13f, 1.25f, 1.05f, 0.08f, 0xFF34597EL, roughness = 0.2f)
            }
        }
        drawMesh(cylinder, x - 3.6f, 2.8f, z + 6.4f, 0.12f, 5.6f, 0.12f, 0.85f, 0.88f, 0.92f, metallic = 0.7f)
        val wave = sin(time * 3.5f) * 4f
        drawMesh(box, x - 3.05f, 5.2f, z + 6.4f, 1.05f, 0.34f, 0.04f, 0.92f, 0.12f, 0.14f, rotY = wave)
        drawMesh(box, x - 3.05f, 4.86f, z + 6.4f, 1.05f, 0.34f, 0.04f, 0.95f, 0.95f, 0.96f, rotY = wave)
    }

    private fun drawHouse(x: Float, z: Float, wallHex: Long, roofHex: Long, glow: Float) {
        drawHexBox(x, 1.6f, z, 4.6f, 3.2f, 5.2f, wallHex, roughness = 0.8f)
        drawHexBox(x, 3.6f, z, 5.2f, 0.9f, 5.8f, roofHex, roughness = 0.75f)
        drawHexBox(x, 4.3f, z, 3.4f, 0.7f, 4.2f, roofHex, roughness = 0.75f)
        drawHexBox(x - 0.8f, 1.05f, z - 2.63f, 0.9f, 2.1f, 0.08f, 0xFF4E342EL)
        drawHexBox(x + 1.0f, 1.65f, z - 2.63f, 1.05f, 0.95f, 0.08f, 0xFFFFD54FL, emissiveScale = 0.2f + glow * 0.7f)
    }

    private fun drawShopBuilding(x: Float, z: Float, w: Float, wallHex: Long, signTex: Int, glow: Float) {
        drawHexBox(x, 1.85f, z, w, 3.7f, 5.4f, wallHex, roughness = 0.72f)
        drawMesh(box, x, 3.85f, z - 2.76f, w * 0.86f, 0.92f, 0.08f, 1f, 1f, 1f, rotY = 180f, texId = signTex, texEmissive = 0.25f + glow * 0.55f)
        drawHexBox(x, 1.15f, z - 2.72f, w * 0.7f, 2.2f, 0.08f, 0xFF1A2233L, metallic = 0.4f, roughness = 0.25f)
    }

    private fun drawBasketballCourt(x: Float, z: Float) {
        drawHexBox(x, -0.02f, z, 9.6f, 0.05f, 6.2f, 0xFF194B7AL, roughness = 0.75f)
        drawHexBox(x, 0.00f, z, 8.6f, 0.04f, 5.2f, 0xFFC96030L, roughness = 0.75f)
        drawMesh(box, x, 0.03f, z, 0.12f, 0.02f, 5.2f, 0.95f, 0.95f, 0.95f)
        for (dir in listOf(-1f, 1f)) {
            val hx = x + dir * 4.35f
            drawMesh(cylinder, hx, 1.45f, z, 0.14f, 2.9f, 0.14f, 0.22f, 0.25f, 0.3f, metallic = 0.7f)
            drawMesh(box, hx - dir * 0.22f, 2.75f, z, 0.08f, 0.85f, 1.25f, 0.95f, 0.96f, 0.98f)
            drawMesh(cylinder, hx - dir * 0.45f, 2.48f, z, 0.44f, 0.06f, 0.44f, 1f, 0.38f, 0.1f)
        }
    }

    private fun drawTree(x: Float, z: Float) {
        drawMesh(cylinder, x, 1.15f, z, 0.34f, 2.3f, 0.34f, 0.36f, 0.24f, 0.15f, roughness = 0.9f)
        drawMesh(cone, x, 2.55f, z, 2.2f, 1.65f, 2.2f, 0.12f, 0.42f, 0.21f, roughness = 0.82f)
        drawMesh(cone, x, 3.35f, z, 1.65f, 1.4f, 1.65f, 0.16f, 0.50f, 0.24f, roughness = 0.82f)
    }

    private fun drawStreetLamp(x: Float, z: Float, glow: Float) {
        drawMesh(cylinder, x, 2.15f, z, 0.10f, 4.3f, 0.10f, 0.16f, 0.19f, 0.24f, metallic = 0.75f, roughness = 0.35f)
        drawMesh(box, x, 4.25f, z + 0.5f, 0.12f, 0.08f, 1.1f, 0.2f, 0.22f, 0.28f, metallic = 0.7f)
        drawMesh(box, x, 4.17f, z + 0.95f, 0.36f, 0.08f, 0.28f, 1f, 0.9f, 0.65f, er = 1f * glow, eg = 0.85f * glow, eb = 0.48f * glow)
    }

    private fun drawVehicle(v: TrafficVehicle, nightFactor: Float) {
        val (r, g, b) = hexRgb(v.colorHex)
        val rot = if (v.dir > 0f) 90f else -90f
        if (v.isCar) {
            drawMesh(box, v.x, 0.48f, v.z, 1.68f, 0.56f, 3.55f, r, g, b, rotY = rot, metallic = 0.52f, roughness = 0.26f)
            drawMesh(box, v.x, 0.98f, v.z, 1.46f, 0.52f, 1.95f, 0.16f, 0.22f, 0.30f, rotY = rot, metallic = 0.35f, roughness = 0.18f)
            for (wx in listOf(-0.82f, 0.82f)) {
                for (wz in listOf(-1.15f, 1.15f)) {
                    drawMesh(cylinder, v.x + wz * v.dir, 0.26f, v.z + wx, 0.48f, 0.22f, 0.48f, 0.08f, 0.09f, 0.1f, rotX = 90f)
                }
            }
            val headGlow = 0.4f + nightFactor * 0.9f
            drawMesh(box, v.x + 1.78f * v.dir, 0.52f, v.z - 0.52f, 0.08f, 0.16f, 0.3f, 1f, 0.95f, 0.7f, er = headGlow, eg = headGlow * 0.9f, eb = headGlow * 0.6f)
            drawMesh(box, v.x + 1.78f * v.dir, 0.52f, v.z + 0.52f, 0.08f, 0.16f, 0.3f, 1f, 0.95f, 0.7f, er = headGlow, eg = headGlow * 0.9f, eb = headGlow * 0.6f)
            drawMesh(box, v.x - 1.78f * v.dir, 0.54f, v.z, 0.08f, 0.14f, 1.2f, 1f, 0.12f, 0.15f, er = 0.7f, eg = 0.05f, eb = 0.05f)
        } else {
            drawMesh(box, v.x, 0.48f, v.z, 0.46f, 0.42f, 1.45f, r, g, b, rotY = rot, metallic = 0.35f, roughness = 0.32f)
            drawMesh(box, v.x + 0.42f * v.dir, 0.85f, v.z, 0.58f, 0.12f, 0.14f, 0.15f, 0.17f, 0.22f, rotY = rot)
            drawMesh(box, v.x + 0.72f * v.dir, 0.66f, v.z, 0.1f, 0.14f, 0.18f, 1f, 0.96f, 0.72f, er = 0.8f, eg = 0.75f, eb = 0.5f)
            drawMesh(box, v.x, 0.98f, v.z, 0.36f, 0.52f, 0.28f, 0.16f, 0.28f, 0.48f, rotY = rot)
            drawMesh(box, v.x, 1.40f, v.z, 0.26f, 0.26f, 0.26f, 0.14f, 0.16f, 0.2f, rotY = rot)
        }
    }

    fun drawHumanRig(
        x: Float, y: Float, z: Float,
        yawDeg: Float,
        shirtHex: Long,
        pantsHex: Long,
        skinHex: Long,
        walkPhase: Float,
        sitting: Boolean,
        typingTime: Float = 0f,
        badgeHex: Long? = null
    ) {
        val (sr, sg, sb) = hexRgb(shirtHex)
        val (pr, pg, pb) = hexRgb(pantsHex)
        val (kr, kg, kb) = hexRgb(skinHex)
        val swing = if (sitting) 0f else sin(walkPhase) * 26f
        val armSwing = if (sitting) -58f + sin(typingTime * 11f) * 10f else -swing
        val baseLift = if (sitting) -0.14f else 0f

        val (fx, fz) = VecMath.forwardXZ(yawDeg)
        val (rx, rz) = VecMath.rightXZ(yawDeg)

        drawMesh(box, x, y + 1.04f + baseLift, z, 0.42f, 0.52f, 0.24f, sr, sg, sb, rotY = yawDeg, roughness = 0.72f)
        drawMesh(box, x, y + 1.48f + baseLift, z, 0.28f, 0.28f, 0.28f, kr, kg, kb, rotY = yawDeg, roughness = 0.65f)
        drawMesh(box, x, y + 1.60f + baseLift, z, 0.30f, 0.10f, 0.30f, 0.10f, 0.09f, 0.09f, rotY = yawDeg)

        drawMesh(box, x - rx * 0.27f + (if (sitting) fx * 0.14f else 0f), y + 1.05f + baseLift, z - rz * 0.27f + (if (sitting) fz * 0.14f else 0f), 0.13f, 0.42f, 0.13f, sr, sg, sb, rotY = yawDeg, rotX = armSwing)
        drawMesh(box, x + rx * 0.27f + (if (sitting) fx * 0.14f else 0f), y + 1.05f + baseLift, z + rz * 0.27f + (if (sitting) fz * 0.14f else 0f), 0.13f, 0.42f, 0.13f, sr, sg, sb, rotY = yawDeg, rotX = if (sitting) -58f - sin(typingTime * 11f) * 10f else -armSwing)

        val legY = if (sitting) y + 0.52f else y + 0.42f
        val legRot = if (sitting) -86f else swing
        drawMesh(box, x - rx * 0.11f + (if (sitting) fx * 0.18f else 0f), legY, z - rz * 0.11f + (if (sitting) fz * 0.18f else 0f), 0.16f, 0.56f, 0.16f, pr, pg, pb, rotY = yawDeg, rotX = legRot)
        drawMesh(box, x + rx * 0.11f + (if (sitting) fx * 0.18f else 0f), legY, z + rz * 0.11f + (if (sitting) fz * 0.18f else 0f), 0.16f, 0.56f, 0.16f, pr, pg, pb, rotY = yawDeg, rotX = if (sitting) -86f else -swing)

        if (badgeHex != null) {
            val (br, bg, bb) = hexRgb(badgeHex)
            drawMesh(diamond, x, y + 1.92f + baseLift + 0.05f * sin(typingTime * 4f), z, 0.15f, 0.21f, 0.15f, br, bg, bb, rotY = typingTime * 90f, er = br * 0.75f, eg = bg * 0.75f, eb = bb * 0.75f)
        }
    }

    fun drawRainStreaks(px: Float, pz: Float, time: Float) {
        for (i in 0 until 42) {
            val rx = px + (((i * 73) % 100) / 100f - 0.5f) * 18f
            val rz = pz + (((i * 41) % 100) / 100f - 0.5f) * 18f
            val ry = 8f - ((time * 16f + i * 1.9f) % 8.5f)
            drawMesh(box, rx, ry, rz, 0.025f, 0.65f, 0.025f, 0.72f, 0.86f, 1f, a = 0.35f, er = 0.25f, eg = 0.35f, eb = 0.55f)
        }
    }
}
