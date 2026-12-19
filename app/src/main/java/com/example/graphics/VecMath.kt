package com.example.graphics

import android.opengl.Matrix
import kotlin.math.cos
import kotlin.math.sin

object VecMath {
    fun identity(out: FloatArray = FloatArray(16)): FloatArray {
        Matrix.setIdentityM(out, 0)
        return out
    }

    fun setModelTRS(
        out: FloatArray,
        tx: Float, ty: Float, tz: Float,
        rotYDeg: Float = 0f,
        rotXDeg: Float = 0f,
        rotZDeg: Float = 0f,
        sx: Float = 1f, sy: Float = 1f, sz: Float = 1f
    ) {
        Matrix.setIdentityM(out, 0)
        Matrix.translateM(out, 0, tx, ty, tz)
        if (rotYDeg != 0f) Matrix.rotateM(out, 0, rotYDeg, 0f, 1f, 0f)
        if (rotXDeg != 0f) Matrix.rotateM(out, 0, rotXDeg, 1f, 0f, 0f)
        if (rotZDeg != 0f) Matrix.rotateM(out, 0, rotZDeg, 0f, 0f, 1f)
        Matrix.scaleM(out, 0, sx, sy, sz)
    }

    fun degToRad(deg: Float): Float = (deg * Math.PI / 180.0).toFloat()

    fun forwardXZ(yawDeg: Float): Pair<Float, Float> {
        val r = degToRad(yawDeg)
        return sin(r) to cos(r)
    }

    fun rightXZ(yawDeg: Float): Pair<Float, Float> {
        val r = degToRad(yawDeg)
        return cos(r) to -sin(r)
    }
}
