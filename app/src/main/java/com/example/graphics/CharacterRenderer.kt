package com.example.graphics

import android.opengl.GLES30
import com.example.model.NpcType
import com.example.model.StaffRole
import kotlin.math.abs
import kotlin.math.sin

data class CharacterOutfit(
    val shirtHex: Long,
    val pantsHex: Long,
    val skinHex: Long,
    val hairHex: Long = 0xFF1F1B1AL,
    val shoeHex: Long = 0xFFF1F5F9L,
    val hasHeadphones: Boolean = false,
    val headphoneHex: Long = 0xFF22D3EEL,
    val hasHelmet: Boolean = false,
    val helmetHex: Long = 0xFF10B981L,
    val hasCap: Boolean = false,
    val capHex: Long = 0xFFEF4444L,
    val hasGlasses: Boolean = false,
    val hasBackpack: Boolean = false,
    val backpackHex: Long = 0xFF334155L,
    val hasTie: Boolean = false,
    val tieHex: Long = 0xFFEF4444L,
    val hasApron: Boolean = false,
    val apronHex: Long = 0xFFF59E0BL,
    val isPlayer: Boolean = false,
    val angry: Boolean = false,
    val happy: Boolean = false,
    val heightScale: Float = 1.0f
)

class CharacterRenderer(
    private val shader: ShaderProgram,
    private val box: GlMesh,
    private val sphere: GlMesh,
    private val capsule: GlMesh,
    private val cylinder: GlMesh,
    private val diamond: GlMesh
) {
    private val model = FloatArray(16)

    private fun rgb(hex: Long): Triple<Float, Float, Float> = Triple(
        ((hex shr 16) and 0xFF) / 255f,
        ((hex shr 8) and 0xFF) / 255f,
        (hex and 0xFF) / 255f
    )

    private fun drawPart(
        mesh: GlMesh,
        tx: Float, ty: Float, tz: Float,
        sx: Float, sy: Float, sz: Float,
        hex: Long,
        rotY: Float = 0f, rotX: Float = 0f, rotZ: Float = 0f,
        metallic: Float = 0.06f,
        roughness: Float = 0.56f,
        emissiveScale: Float = 0f,
        alpha: Float = 1f
    ) {
        val (r, g, b) = rgb(hex)
        VecMath.setModelTRS(model, tx, ty, tz, rotY, rotX, rotZ, sx, sy, sz)
        shader.setMat4("uModel", model)
        shader.setVec4("uBaseColor", r, g, b, alpha)
        shader.setFloat("uMetallic", metallic)
        shader.setFloat("uRoughness", roughness)
        shader.setVec3("uEmissive", r * emissiveScale, g * emissiveScale, b * emissiveScale)
        shader.setInt("uPattern", ShaderLibrary.PATTERN_SOLID)
        shader.setInt("uUseTexture", 0)
        mesh.draw()
    }

    fun outfitForNpc(type: NpcType, angry: Boolean, happy: Boolean): CharacterOutfit {
        return when (type) {
            NpcType.ANAK_SD -> CharacterOutfit(
                shirtHex = 0xFFF8FAFC, pantsHex = 0xFFDC2626, skinHex = 0xFFD9A67D,
                hasCap = true, capHex = 0xFFDC2626, hasTie = true, tieHex = 0xFFDC2626,
                hasBackpack = true, backpackHex = 0xFF2563EB, heightScale = 0.84f,
                angry = angry, happy = happy
            )
            NpcType.ANAK_SMP -> CharacterOutfit(
                shirtHex = 0xFFF8FAFC, pantsHex = 0xFF1D4ED8, skinHex = 0xFFD4A37B,
                hasTie = true, tieHex = 0xFF1E40AF, hasBackpack = true, backpackHex = 0xFF334155,
                heightScale = 0.92f, angry = angry, happy = happy
            )
            NpcType.ANAK_SMA -> CharacterOutfit(
                shirtHex = 0xFFF8FAFC, pantsHex = 0xFF64748B, skinHex = 0xFFD7A882,
                hasTie = true, tieHex = 0xFF475569, hasBackpack = true, backpackHex = 0xFF0F172A,
                hairHex = 0xFF272221, heightScale = 0.98f, angry = angry, happy = happy
            )
            NpcType.MAHASISWA -> CharacterOutfit(
                shirtHex = 0xFF0D9488, pantsHex = 0xFF1E293B, skinHex = 0xFFCC9970,
                hasGlasses = true, hasBackpack = true, backpackHex = 0xFF78350F,
                hairHex = 0xFF2D211C, angry = angry, happy = happy
            )
            NpcType.GAMER_PRO -> CharacterOutfit(
                shirtHex = 0xFF0F172A, pantsHex = 0xFF1E293B, skinHex = 0xFFDAB08C,
                hasHeadphones = true, headphoneHex = 0xFF22D3EE, hairHex = 0xFF18181B,
                shoeHex = 0xFF22D3EE, angry = angry, happy = happy
            )
            NpcType.STREAMER -> CharacterOutfit(
                shirtHex = 0xFF7C3AED, pantsHex = 0xFF111827, skinHex = 0xFFDEB28E,
                hasHeadphones = true, headphoneHex = 0xFFFB7185, hairHex = 0xFF4C1D95,
                shoeHex = 0xFFFB7185, angry = angry, happy = happy
            )
            NpcType.PEKERJA_KANTOR -> CharacterOutfit(
                shirtHex = 0xFFE2E8F0, pantsHex = 0xFF1E293B, skinHex = 0xFFCB966E,
                hasTie = true, tieHex = 0xFF0284C7, hasGlasses = true, shoeHex = 0xFF111827,
                angry = angry, happy = happy
            )
            NpcType.OJOL -> CharacterOutfit(
                shirtHex = 0xFF16A34A, pantsHex = 0xFF1F2937, skinHex = 0xFFC08A60,
                hasHelmet = true, helmetHex = 0xFF16A34A, shoeHex = 0xFF111827,
                angry = angry, happy = happy
            )
            NpcType.WARGA_LOKAL -> CharacterOutfit(
                shirtHex = 0xFFEA580C, pantsHex = 0xFF44403C, skinHex = 0xFFC89368,
                hasCap = true, capHex = 0xFF1E293B, angry = angry, happy = happy
            )
            NpcType.TEKNISI_LEPAS -> CharacterOutfit(
                shirtHex = 0xFF2563EB, pantsHex = 0xFF1E293B, skinHex = 0xFFCE9A72,
                hasCap = true, capHex = 0xFF0EA5E9, hasGlasses = true, angry = angry, happy = happy
            )
            NpcType.PELANGGAN_VIP -> CharacterOutfit(
                shirtHex = 0xFF18181B, pantsHex = 0xFF09090B, skinHex = 0xFFD9AE8B,
                hasTie = true, tieHex = 0xFFFBBF24, hasGlasses = true, shoeHex = 0xFFFBBF24,
                angry = angry, happy = happy
            )
            NpcType.PEMILIK_TOKO -> CharacterOutfit(
                shirtHex = 0xFFDB2777, pantsHex = 0xFF3F2723, skinHex = 0xFFCA946A,
                hasApron = true, apronHex = 0xFFFDE68A, angry = angry, happy = happy
            )
        }
    }

    fun outfitForStaff(role: StaffRole): CharacterOutfit = when (role) {
        StaffRole.KASIR -> CharacterOutfit(
            shirtHex = 0xFF0F172A, pantsHex = 0xFF1E293B, skinHex = 0xFFD9A67D,
            hasApron = true, apronHex = 0xFF22D3EE, hasCap = true, capHex = 0xFF0E7490
        )
        StaffRole.TEKNISI -> CharacterOutfit(
            shirtHex = 0xFF1E293B, pantsHex = 0xFF0F172A, skinHex = 0xFFD09C74,
            hasApron = true, apronHex = 0xFFFB923C, hasGlasses = true
        )
        StaffRole.OB -> CharacterOutfit(
            shirtHex = 0xFF059669, pantsHex = 0xFF1E293B, skinHex = 0xFFCB966E,
            hasCap = true, capHex = 0xFF047857
        )
        StaffRole.SATPAM -> CharacterOutfit(
            shirtHex = 0xFF1E3A8A, pantsHex = 0xFF0F172A, skinHex = 0xFFC58D64,
            hasCap = true, capHex = 0xFF1E293B, hasTie = true, tieHex = 0xFFFBBF24
        )
    }

    fun playerOutfit(): CharacterOutfit = CharacterOutfit(
        shirtHex = 0xFF0EA5E9, pantsHex = 0xFF0F172A, skinHex = 0xFFD9A67D,
        hairHex = 0xFF1C1917, shoeHex = 0xFFF8FAFC,
        hasHeadphones = true, headphoneHex = 0xFFFB923C,
        hasBackpack = true, backpackHex = 0xFF1E293B,
        isPlayer = true
    )

    fun drawCharacter(
        x: Float, y: Float, z: Float,
        yawDeg: Float,
        outfit: CharacterOutfit,
        walkPhase: Float,
        sitting: Boolean,
        time: Float,
        badgeHex: Long? = null
    ) {
        val s = outfit.heightScale
        val (fx, fz) = VecMath.forwardXZ(yawDeg)
        val (rx, rz) = VecMath.rightXZ(yawDeg)

        val walking = !sitting && abs(sin(walkPhase)) > 0.04f
        val bob = if (sitting) 0f else abs(sin(walkPhase)) * 0.045f * s
        val swing = if (sitting) 0f else sin(walkPhase) * 28f
        val armSwing = if (sitting) -60f + sin(time * 10f) * 9f else -swing
        val baseLift = (if (sitting) -0.14f else bob)

        // Helper for local-to-world placement facing yawDeg
        fun lx(localRight: Float, localFwd: Float): Float = x + rx * localRight * s + fx * localFwd * s
        fun lz(localRight: Float, localFwd: Float): Float = z + rz * localRight * s + fz * localFwd * s

        // Ground contact shadow disc (eliminates floating feel!)
        if (!sitting && y < 0.8f) {
            val shScale = (1f - y * 0.5f).coerceIn(0.4f, 1f) * 0.62f * s
            drawPart(cylinder, x, 0.015f, z, shScale, 0.01f, shScale, 0xFF000000, alpha = 0.34f, roughness = 1f)
        }

        // ---- LEGS & SNEAKERS ----
        val legY = if (sitting) y + 0.50f * s else y + 0.42f * s
        val legFwd = if (sitting) 0.18f else 0f
        val legRotL = if (sitting) -86f else swing
        val legRotR = if (sitting) -86f else -swing
        drawPart(capsule, lx(-0.11f, legFwd), legY, lz(-0.11f, legFwd), 0.17f * s, 0.56f * s, 0.17f * s, outfit.pantsHex, yawDeg, legRotL)
        drawPart(capsule, lx( 0.11f, legFwd), legY, lz( 0.11f, legFwd), 0.17f * s, 0.56f * s, 0.17f * s, outfit.pantsHex, yawDeg, legRotR)

        // Sneakers
        val shoeY = if (sitting) y + 0.24f * s else y + 0.09f * s
        val shoeFwdL = if (sitting) 0.34f else sin(VecMath.degToRad(swing)) * 0.16f
        val shoeFwdR = if (sitting) 0.34f else sin(VecMath.degToRad(-swing)) * 0.16f
        drawPart(box, lx(-0.11f, shoeFwdL + 0.04f), shoeY, lz(-0.11f, shoeFwdL + 0.04f), 0.17f * s, 0.11f * s, 0.28f * s, outfit.shoeHex, yawDeg, roughness = 0.45f)
        drawPart(box, lx( 0.11f, shoeFwdR + 0.04f), shoeY, lz( 0.11f, shoeFwdR + 0.04f), 0.17f * s, 0.11f * s, 0.28f * s, outfit.shoeHex, yawDeg, roughness = 0.45f)

        // ---- ROUNDED TORSO ----
        val torsoY = y + (0.98f + baseLift) * s
        drawPart(capsule, x, torsoY, z, 0.44f * s, 0.58f * s, 0.29f * s, outfit.shirtHex, yawDeg, roughness = 0.62f)
        // Hoodie / Shirt collar trim
        drawPart(cylinder, x, torsoY + 0.26f * s, z, 0.24f * s, 0.08f * s, 0.24f * s, if (outfit.isPlayer) 0xFF0F172A else outfit.shirtHex, yawDeg)
        // Player streetwear chest stripe
        if (outfit.isPlayer) {
            drawPart(box, lx(0f, 0.14f), torsoY + 0.04f * s, lz(0f, 0.14f), 0.32f * s, 0.08f * s, 0.03f * s, 0xFFFB923C, yawDeg, emissiveScale = 0.35f)
        }
        // Neck
        drawPart(cylinder, x, torsoY + 0.32f * s, z, 0.13f * s, 0.12f * s, 0.13f * s, outfit.skinHex, yawDeg)

        // Optional Tie / Apron / Backpack
        if (outfit.hasTie) {
            drawPart(box, lx(0f, 0.15f), torsoY + 0.06f * s, lz(0f, 0.15f), 0.07f * s, 0.28f * s, 0.03f * s, outfit.tieHex, yawDeg)
        }
        if (outfit.hasApron) {
            drawPart(box, lx(0f, 0.145f), torsoY - 0.06f * s, lz(0f, 0.145f), 0.30f * s, 0.42f * s, 0.04f * s, outfit.apronHex, yawDeg)
        }
        if (outfit.hasBackpack && !sitting) {
            drawPart(capsule, lx(0f, -0.19f), torsoY + 0.02f * s, lz(0f, -0.19f), 0.32f * s, 0.42f * s, 0.19f * s, outfit.backpackHex, yawDeg, roughness = 0.65f)
        }

        // ---- SHOULDERS, ARMS & HANDS ----
        val shoulderY = torsoY + 0.18f * s
        val armFwd = if (sitting) 0.16f else 0f
        drawPart(sphere, lx(-0.25f, 0f), shoulderY, lz(-0.25f, 0f), 0.16f * s, 0.16f * s, 0.16f * s, outfit.shirtHex, yawDeg)
        drawPart(sphere, lx( 0.25f, 0f), shoulderY, lz( 0.25f, 0f), 0.16f * s, 0.16f * s, 0.16f * s, outfit.shirtHex, yawDeg)

        drawPart(capsule, lx(-0.26f, armFwd), torsoY + 0.01f * s, lz(-0.26f, armFwd), 0.13f * s, 0.42f * s, 0.13f * s, outfit.shirtHex, yawDeg, armSwing)
        drawPart(capsule, lx( 0.26f, armFwd), torsoY + 0.01f * s, lz( 0.26f, armFwd), 0.13f * s, 0.42f * s, 0.13f * s, outfit.shirtHex, yawDeg, if (sitting) -60f - sin(time * 10f) * 9f else -armSwing)

        // Rounded hands
        val handY = if (sitting) torsoY - 0.02f * s else torsoY - 0.19f * s
        val handFwdL = if (sitting) 0.30f else sin(VecMath.degToRad(armSwing)) * 0.16f
        val handFwdR = if (sitting) 0.30f else sin(VecMath.degToRad(-armSwing)) * 0.16f
        drawPart(sphere, lx(-0.26f, handFwdL), handY, lz(-0.26f, handFwdL), 0.11f * s, 0.11f * s, 0.11f * s, outfit.skinHex, yawDeg)
        drawPart(sphere, lx( 0.26f, handFwdR), handY, lz( 0.26f, handFwdR), 0.11f * s, 0.11f * s, 0.11f * s, outfit.skinHex, yawDeg)

        // ---- STYLED ROUND HEAD & EXPRESSIVE FACE ----
        val headY = torsoY + 0.56f * s
        // Main head sphere (slightly stylized larger anime/indie proportion!)
        drawPart(sphere, x, headY, z, 0.42f * s, 0.42f * s, 0.41f * s, outfit.skinHex, yawDeg, roughness = 0.52f)
        // Ears
        drawPart(sphere, lx(-0.20f, 0f), headY - 0.01f * s, lz(-0.20f, 0f), 0.09f * s, 0.11f * s, 0.07f * s, outfit.skinHex, yawDeg)
        drawPart(sphere, lx( 0.20f, 0f), headY - 0.01f * s, lz( 0.20f, 0f), 0.09f * s, 0.11f * s, 0.07f * s, outfit.skinHex, yawDeg)

        if (!outfit.hasHelmet) {
            // Eyes (dark pupils + cute white catchlight glints)
            drawPart(sphere, lx(-0.08f, 0.19f), headY + 0.02f * s, lz(-0.08f, 0.19f), 0.055f * s, 0.07f * s, 0.03f * s, 0xFF0F172A, yawDeg, roughness = 0.15f)
            drawPart(sphere, lx( 0.08f, 0.19f), headY + 0.02f * s, lz( 0.08f, 0.19f), 0.055f * s, 0.07f * s, 0.03f * s, 0xFF0F172A, yawDeg, roughness = 0.15f)
            drawPart(sphere, lx(-0.068f, 0.205f), headY + 0.04f * s, lz(-0.068f, 0.205f), 0.02f * s, 0.02f * s, 0.015f * s, 0xFFFFFFFF, yawDeg, emissiveScale = 0.5f)
            drawPart(sphere, lx( 0.092f, 0.205f), headY + 0.04f * s, lz( 0.092f, 0.205f), 0.02f * s, 0.02f * s, 0.015f * s, 0xFFFFFFFF, yawDeg, emissiveScale = 0.5f)

            // Eyebrows (expressive angry / happy / calm)
            val browTilt = if (outfit.angry) 18f else if (outfit.happy) -8f else 0f
            drawPart(box, lx(-0.08f, 0.19f), headY + 0.09f * s, lz(-0.08f, 0.19f), 0.075f * s, 0.018f * s, 0.02f * s, outfit.hairHex, yawDeg, rotZ = -browTilt)
            drawPart(box, lx( 0.08f, 0.19f), headY + 0.09f * s, lz( 0.08f, 0.19f), 0.075f * s, 0.018f * s, 0.02f * s, outfit.hairHex, yawDeg, rotZ = browTilt)

            // Subtle hair volume
            drawPart(sphere, lx(0f, -0.02f), headY + 0.11f * s, lz(0f, -0.02f), 0.44f * s, 0.28f * s, 0.43f * s, outfit.hairHex, yawDeg, roughness = 0.65f)
            drawPart(sphere, lx(-0.07f, 0.14f), headY + 0.16f * s, lz(-0.07f, 0.14f), 0.22f * s, 0.13f * s, 0.18f * s, outfit.hairHex, yawDeg)
            drawPart(sphere, lx( 0.09f, 0.12f), headY + 0.15f * s, lz( 0.09f, 0.12f), 0.19f * s, 0.11f * s, 0.17f * s, outfit.hairHex, yawDeg)
        }

        // Glasses / Sunglasses
        if (outfit.hasGlasses && !outfit.hasHelmet) {
            drawPart(box, lx(-0.085f, 0.205f), headY + 0.02f * s, lz(-0.085f, 0.205f), 0.11f * s, 0.07f * s, 0.02f * s, 0xFF0F172A, yawDeg, metallic = 0.7f, roughness = 0.15f)
            drawPart(box, lx( 0.085f, 0.205f), headY + 0.02f * s, lz( 0.085f, 0.205f), 0.11f * s, 0.07f * s, 0.02f * s, 0xFF0F172A, yawDeg, metallic = 0.7f, roughness = 0.15f)
            drawPart(box, lx(0f, 0.205f), headY + 0.025f * s, lz(0f, 0.205f), 0.07f * s, 0.018f * s, 0.02f * s, 0xFF1E293B, yawDeg)
        }

        // Cap
        if (outfit.hasCap && !outfit.hasHelmet) {
            drawPart(sphere, x, headY + 0.14f * s, z, 0.45f * s, 0.24f * s, 0.44f * s, outfit.capHex, yawDeg, roughness = 0.55f)
            drawPart(box, lx(0f, 0.22f), headY + 0.09f * s, lz(0f, 0.22f), 0.30f * s, 0.04f * s, 0.20f * s, outfit.capHex, yawDeg)
        }

        // Ojol Helmet with glossy dark visor
        if (outfit.hasHelmet) {
            drawPart(sphere, x, headY + 0.04f * s, z, 0.48f * s, 0.46f * s, 0.48f * s, outfit.helmetHex, yawDeg, metallic = 0.28f, roughness = 0.24f)
            drawPart(box, lx(0f, 0.20f), headY + 0.03f * s, lz(0f, 0.20f), 0.32f * s, 0.14f * s, 0.12f * s, 0xFF0F172A, yawDeg, metallic = 0.8f, roughness = 0.12f)
        }

        // Gaming Headphones with glowing RGB earcups!
        if (outfit.hasHeadphones && !outfit.hasHelmet) {
            drawPart(sphere, x, headY + 0.22f * s, z, 0.46f * s, 0.08f * s, 0.11f * s, 0xFF1E293B, yawDeg)
            drawPart(cylinder, lx(-0.23f, 0f), headY + 0.02f * s, lz(-0.23f, 0f), 0.17f * s, 0.08f * s, 0.17f * s, outfit.headphoneHex, yawDeg, rotZ = 90f, emissiveScale = 0.7f)
            drawPart(cylinder, lx( 0.23f, 0f), headY + 0.02f * s, lz( 0.23f, 0f), 0.17f * s, 0.08f * s, 0.17f * s, outfit.headphoneHex, yawDeg, rotZ = 90f, emissiveScale = 0.7f)
        }

        // Subtle floating status diamond when happy/angry/playing
        if (badgeHex != null) {
            drawPart(diamond, x, headY + 0.42f * s + 0.04f * sin(time * 4f), z, 0.13f, 0.18f, 0.13f, badgeHex, rotY = time * 110f, emissiveScale = 0.85f)
        }
        // Reset active texture state safely
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, 0)
    }
}
