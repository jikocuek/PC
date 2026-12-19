package com.example.graphics

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.graphics.Typeface
import android.opengl.GLES30
import android.opengl.GLUtils
import com.example.R

class TextureAtlas(context: Context) {
    val floorTileTex: Int
    val brickWallTex: Int
    val esportsPosterTex: Int
    val signWarnetTex: Int
    val signWarkopTex: Int
    val signSchoolTex: Int
    val signBengkelTex: Int
    val signTokoPcTex: Int

    init {
        floorTileTex = loadDrawableTexture(context, R.drawable.img_tex_floor_tile_1797654036287, repeat = true)
        brickWallTex = loadDrawableTexture(context, R.drawable.img_tex_brick_wall_1797654036230, repeat = true)
        esportsPosterTex = loadDrawableTexture(context, R.drawable.img_tex_esports_poster_1797654036953, repeat = false)

        signWarnetTex = createSignTexture(
            title = "WARNET LIFE",
            subtitle = "GAMING ARENA • OPEN 24 JAM",
            bgTop = "#0C111B",
            bgBot = "#141D2E",
            borderHex = "#F59E0B",
            titleHex = "#F8FAFC",
            subHex = "#38BDF8"
        )
        signWarkopTex = createSignTexture(
            title = "WARKOP BAROKAH",
            subtitle = "KOPI • INDOMIE • GORENGAN",
            bgTop = "#451A03",
            bgBot = "#78350F",
            borderHex = "#FBBF24",
            titleHex = "#FEF3C7",
            subHex = "#FCD34D"
        )
        signSchoolTex = createSignTexture(
            title = "SMA HARAPAN JAYA",
            subtitle = "KOTA NUSANTARA",
            bgTop = "#0F2942",
            bgBot = "#1E3A5F",
            borderHex = "#E2E8F0",
            titleHex = "#FFFFFF",
            subHex = "#93C5FD"
        )
        signBengkelTex = createSignTexture(
            title = "BENGKEL JAYA",
            subtitle = "SERVIS & SPARE PART MOTOR",
            bgTop = "#1F1215",
            bgBot = "#3F1D24",
            borderHex = "#EF4444",
            titleHex = "#FEE2E2",
            subHex = "#FCA5A5"
        )
        signTokoPcTex = createSignTexture(
            title = "TOKO PC PRO",
            subtitle = "RAKIT GAMING • PERIPHERAL",
            bgTop = "#0D1C26",
            bgBot = "#112D3E",
            borderHex = "#38BDF8",
            titleHex = "#E0F2FE",
            subHex = "#7DD3FC"
        )
    }

    private fun loadDrawableTexture(context: Context, resId: Int, repeat: Boolean): Int {
        val opts = BitmapFactory.Options().apply { inScaled = false }
        val bmp = BitmapFactory.decodeResource(context.resources, resId, opts) ?: return 0
        val id = uploadBitmap(bmp, repeat)
        bmp.recycle()
        return id
    }

    private fun createSignTexture(
        title: String,
        subtitle: String,
        bgTop: String,
        bgBot: String,
        borderHex: String,
        titleHex: String,
        subHex: String
    ): Int {
        val w = 512
        val h = 160
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, 0f, h.toFloat(),
                Color.parseColor(bgTop), Color.parseColor(bgBot),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 10f
            color = Color.parseColor(borderHex)
        }
        canvas.drawRect(8f, 8f, w - 8f, h - 8f, borderPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor(titleHex)
            textSize = 52f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            letterSpacing = 0.08f
        }
        canvas.drawText(title, w / 2f, 84f, titlePaint)

        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor(subHex)
            textSize = 22f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            letterSpacing = 0.14f
        }
        canvas.drawText(subtitle, w / 2f, 126f, subPaint)

        val id = uploadBitmap(bmp, repeat = false)
        bmp.recycle()
        return id
    }

    private fun uploadBitmap(bmp: Bitmap, repeat: Boolean): Int {
        val ids = IntArray(1)
        GLES30.glGenTextures(1, ids, 0)
        val texId = ids[0]
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, texId)
        val wrap = if (repeat) GLES30.GL_REPEAT else GLES30.GL_CLAMP_TO_EDGE
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_WRAP_S, wrap)
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_WRAP_T, wrap)
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_MIN_FILTER, GLES30.GL_LINEAR_MIPMAP_LINEAR)
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_MAG_FILTER, GLES30.GL_LINEAR)
        GLUtils.texImage2D(GLES30.GL_TEXTURE_2D, 0, bmp, 0)
        GLES30.glGenerateMipmap(GLES30.GL_TEXTURE_2D)
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, 0)
        return texId
    }
}
