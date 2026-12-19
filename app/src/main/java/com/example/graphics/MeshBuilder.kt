package com.example.graphics

import android.opengl.GLES30
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

class GlMesh(
    val vao: Int,
    val vbo: Int,
    val vertexCount: Int
) {
    fun draw() {
        GLES30.glBindVertexArray(vao)
        GLES30.glDrawArrays(GLES30.GL_TRIANGLES, 0, vertexCount)
    }

    fun delete() {
        GLES30.glDeleteBuffers(1, intArrayOf(vbo), 0)
        GLES30.glDeleteVertexArrays(1, intArrayOf(vao), 0)
    }
}

object MeshBuilder {

    private fun upload(data: FloatArray): GlMesh {
        val bb = ByteBuffer.allocateDirect(data.size * 4).order(ByteOrder.nativeOrder())
        val fb: FloatBuffer = bb.asFloatBuffer()
        fb.put(data).position(0)

        val vaoArr = IntArray(1)
        val vboArr = IntArray(1)
        GLES30.glGenVertexArrays(1, vaoArr, 0)
        GLES30.glGenBuffers(1, vboArr, 0)

        GLES30.glBindVertexArray(vaoArr[0])
        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, vboArr[0])
        GLES30.glBufferData(GLES30.GL_ARRAY_BUFFER, data.size * 4, fb, GLES30.GL_STATIC_DRAW)

        val stride = 8 * 4
        GLES30.glEnableVertexAttribArray(0)
        GLES30.glVertexAttribPointer(0, 3, GLES30.GL_FLOAT, false, stride, 0)
        GLES30.glEnableVertexAttribArray(1)
        GLES30.glVertexAttribPointer(1, 3, GLES30.GL_FLOAT, false, stride, 3 * 4)
        GLES30.glEnableVertexAttribArray(2)
        GLES30.glVertexAttribPointer(2, 2, GLES30.GL_FLOAT, false, stride, 6 * 4)

        GLES30.glBindVertexArray(0)
        return GlMesh(vaoArr[0], vboArr[0], data.size / 8)
    }

    fun createUnitBox(): GlMesh {
        val v = floatArrayOf(
            // Front (+Z)
            -0.5f, -0.5f,  0.5f,  0f, 0f, 1f,  0f, 0f,
             0.5f, -0.5f,  0.5f,  0f, 0f, 1f,  1f, 0f,
             0.5f,  0.5f,  0.5f,  0f, 0f, 1f,  1f, 1f,
            -0.5f, -0.5f,  0.5f,  0f, 0f, 1f,  0f, 0f,
             0.5f,  0.5f,  0.5f,  0f, 0f, 1f,  1f, 1f,
            -0.5f,  0.5f,  0.5f,  0f, 0f, 1f,  0f, 1f,
            // Back (-Z)
             0.5f, -0.5f, -0.5f,  0f, 0f, -1f,  0f, 0f,
            -0.5f, -0.5f, -0.5f,  0f, 0f, -1f,  1f, 0f,
            -0.5f,  0.5f, -0.5f,  0f, 0f, -1f,  1f, 1f,
             0.5f, -0.5f, -0.5f,  0f, 0f, -1f,  0f, 0f,
            -0.5f,  0.5f, -0.5f,  0f, 0f, -1f,  1f, 1f,
             0.5f,  0.5f, -0.5f,  0f, 0f, -1f,  0f, 1f,
            // Right (+X)
             0.5f, -0.5f,  0.5f,  1f, 0f, 0f,  0f, 0f,
             0.5f, -0.5f, -0.5f,  1f, 0f, 0f,  1f, 0f,
             0.5f,  0.5f, -0.5f,  1f, 0f, 0f,  1f, 1f,
             0.5f, -0.5f,  0.5f,  1f, 0f, 0f,  0f, 0f,
             0.5f,  0.5f, -0.5f,  1f, 0f, 0f,  1f, 1f,
             0.5f,  0.5f,  0.5f,  1f, 0f, 0f,  0f, 1f,
            // Left (-X)
            -0.5f, -0.5f, -0.5f, -1f, 0f, 0f,  0f, 0f,
            -0.5f, -0.5f,  0.5f, -1f, 0f, 0f,  1f, 0f,
            -0.5f,  0.5f,  0.5f, -1f, 0f, 0f,  1f, 1f,
            -0.5f, -0.5f, -0.5f, -1f, 0f, 0f,  0f, 0f,
            -0.5f,  0.5f,  0.5f, -1f, 0f, 0f,  1f, 1f,
            -0.5f,  0.5f, -0.5f, -1f, 0f, 0f,  0f, 1f,
            // Top (+Y)
            -0.5f,  0.5f,  0.5f,  0f, 1f, 0f,  0f, 0f,
             0.5f,  0.5f,  0.5f,  0f, 1f, 0f,  1f, 0f,
             0.5f,  0.5f, -0.5f,  0f, 1f, 0f,  1f, 1f,
            -0.5f,  0.5f,  0.5f,  0f, 1f, 0f,  0f, 0f,
             0.5f,  0.5f, -0.5f,  0f, 1f, 0f,  1f, 1f,
            -0.5f,  0.5f, -0.5f,  0f, 1f, 0f,  0f, 1f,
            // Bottom (-Y)
            -0.5f, -0.5f, -0.5f,  0f, -1f, 0f,  0f, 0f,
             0.5f, -0.5f, -0.5f,  0f, -1f, 0f,  1f, 0f,
             0.5f, -0.5f,  0.5f,  0f, -1f, 0f,  1f, 1f,
            -0.5f, -0.5f, -0.5f,  0f, -1f, 0f,  0f, 0f,
             0.5f, -0.5f,  0.5f,  0f, -1f, 0f,  1f, 1f,
            -0.5f, -0.5f,  0.5f,  0f, -1f, 0f,  0f, 1f
        )
        return upload(v)
    }

    /**
     * Smooth UV Sphere (radius 0.5, diameter 1.0) for stylized heads, shoulders, helmets, and joints.
     */
    fun createSphere(stacks: Int = 10, slices: Int = 14): GlMesh {
        val list = ArrayList<Float>(stacks * slices * 6 * 8)
        fun push(theta: Float, phi: Float) {
            val sinT = sin(theta); val cosT = cos(theta)
            val sinP = sin(phi); val cosP = cos(phi)
            val nx = sinT * cosP
            val ny = cosT
            val nz = sinT * sinP
            val r = 0.5f
            list.add(nx * r); list.add(ny * r); list.add(nz * r)
            list.add(nx); list.add(ny); list.add(nz)
            list.add(phi / (2f * PI.toFloat())); list.add(theta / PI.toFloat())
        }
        for (i in 0 until stacks) {
            val t0 = (i.toFloat() / stacks) * PI.toFloat()
            val t1 = ((i + 1).toFloat() / stacks) * PI.toFloat()
            for (j in 0 until slices) {
                val p0 = (j.toFloat() / slices) * 2f * PI.toFloat()
                val p1 = ((j + 1).toFloat() / slices) * 2f * PI.toFloat()
                push(t0, p0); push(t1, p0); push(t1, p1)
                push(t0, p0); push(t1, p1); push(t0, p1)
            }
        }
        return upload(list.toFloatArray())
    }

    /**
     * Smooth rounded capsule (total height ~1.0, diameter ~1.0) for natural stylized limbs and torsos.
     */
    fun createCapsule(rings: Int = 4, slices: Int = 12): GlMesh {
        val list = ArrayList<Float>()
        val r = 0.5f
        val halfCyl = 0.28f
        fun vert(x: Float, y: Float, z: Float, nx: Float, ny: Float, nz: Float, u: Float, v: Float) {
            list.add(x); list.add(y); list.add(z)
            list.add(nx); list.add(ny); list.add(nz)
            list.add(u); list.add(v)
        }
        // Cylinder middle band
        for (j in 0 until slices) {
            val a0 = (j.toFloat() / slices) * 2f * PI.toFloat()
            val a1 = ((j + 1).toFloat() / slices) * 2f * PI.toFloat()
            val c0 = cos(a0); val s0 = sin(a0)
            val c1 = cos(a1); val s1 = sin(a1)
            vert(c0 * r, -halfCyl, s0 * r, c0, 0f, s0, 0f, 0.3f)
            vert(c1 * r, -halfCyl, s1 * r, c1, 0f, s1, 1f, 0.3f)
            vert(c1 * r,  halfCyl, s1 * r, c1, 0f, s1, 1f, 0.7f)
            vert(c0 * r, -halfCyl, s0 * r, c0, 0f, s0, 0f, 0.3f)
            vert(c1 * r,  halfCyl, s1 * r, c1, 0f, s1, 1f, 0.7f)
            vert(c0 * r,  halfCyl, s0 * r, c0, 0f, s0, 0f, 0.7f)
        }
        // Hemispheres
        fun cap(sign: Float, yOff: Float) {
            for (i in 0 until rings) {
                val t0 = (i.toFloat() / rings) * (PI.toFloat() * 0.5f)
                val t1 = ((i + 1).toFloat() / rings) * (PI.toFloat() * 0.5f)
                for (j in 0 until slices) {
                    val p0 = (j.toFloat() / slices) * 2f * PI.toFloat()
                    val p1 = ((j + 1).toFloat() / slices) * 2f * PI.toFloat()
                    fun pt(t: Float, p: Float) {
                        val st = sin(t); val ct = cos(t)
                        val nx = ct * cos(p); val ny = st * sign; val nz = ct * sin(p)
                        vert(nx * r, yOff + ny * r * 0.44f, nz * r, nx, ny, nz, 0.5f, 0.5f)
                    }
                    if (sign > 0f) {
                        pt(t0, p0); pt(t0, p1); pt(t1, p1)
                        pt(t0, p0); pt(t1, p1); pt(t1, p0)
                    } else {
                        pt(t0, p0); pt(t1, p1); pt(t0, p1)
                        pt(t0, p0); pt(t1, p0); pt(t1, p1)
                    }
                }
            }
        }
        cap(1f, halfCyl)
        cap(-1f, -halfCyl)
        return upload(list.toFloatArray())
    }

    fun createCylinder(segments: Int = 16): GlMesh {
        val list = ArrayList<Float>(segments * 12 * 8)
        fun push(x: Float, y: Float, z: Float, nx: Float, ny: Float, nz: Float, u: Float, v: Float) {
            list.add(x); list.add(y); list.add(z)
            list.add(nx); list.add(ny); list.add(nz)
            list.add(u); list.add(v)
        }
        val r = 0.5f
        for (i in 0 until segments) {
            val a0 = (i.toFloat() / segments) * 2f * PI.toFloat()
            val a1 = ((i + 1).toFloat() / segments) * 2f * PI.toFloat()
            val x0 = cos(a0) * r; val z0 = sin(a0) * r
            val x1 = cos(a1) * r; val z1 = sin(a1) * r
            val nx0 = cos(a0); val nz0 = sin(a0)
            val nx1 = cos(a1); val nz1 = sin(a1)
            val u0 = i.toFloat() / segments
            val u1 = (i + 1).toFloat() / segments

            push(x0, -0.5f, z0, nx0, 0f, nz0, u0, 0f)
            push(x1, -0.5f, z1, nx1, 0f, nz1, u1, 0f)
            push(x1, 0.5f, z1, nx1, 0f, nz1, u1, 1f)
            push(x0, -0.5f, z0, nx0, 0f, nz0, u0, 0f)
            push(x1, 0.5f, z1, nx1, 0f, nz1, u1, 1f)
            push(x0, 0.5f, z0, nx0, 0f, nz0, u0, 1f)

            push(0f, 0.5f, 0f, 0f, 1f, 0f, 0.5f, 0.5f)
            push(x1, 0.5f, z1, 0f, 1f, 0f, 0.5f + cos(a1) * 0.5f, 0.5f + sin(a1) * 0.5f)
            push(x0, 0.5f, z0, 0f, 1f, 0f, 0.5f + cos(a0) * 0.5f, 0.5f + sin(a0) * 0.5f)

            push(0f, -0.5f, 0f, 0f, -1f, 0f, 0.5f, 0.5f)
            push(x0, -0.5f, z0, 0f, -1f, 0f, 0.5f + cos(a0) * 0.5f, 0.5f + sin(a0) * 0.5f)
            push(x1, -0.5f, z1, 0f, -1f, 0f, 0.5f + cos(a1) * 0.5f, 0.5f + sin(a1) * 0.5f)
        }
        return upload(list.toFloatArray())
    }

    fun createCone(segments: Int = 14): GlMesh {
        val list = ArrayList<Float>(segments * 6 * 8)
        fun push(x: Float, y: Float, z: Float, nx: Float, ny: Float, nz: Float, u: Float, v: Float) {
            list.add(x); list.add(y); list.add(z)
            list.add(nx); list.add(ny); list.add(nz)
            list.add(u); list.add(v)
        }
        val r = 0.5f
        for (i in 0 until segments) {
            val a0 = (i.toFloat() / segments) * 2f * PI.toFloat()
            val a1 = ((i + 1).toFloat() / segments) * 2f * PI.toFloat()
            val x0 = cos(a0) * r; val z0 = sin(a0) * r
            val x1 = cos(a1) * r; val z1 = sin(a1) * r
            val nLen = 1.12f
            push(0f, 0.5f, 0f, (cos(a0) + cos(a1)) * 0.5f / nLen, 0.5f / nLen, (sin(a0) + sin(a1)) * 0.5f / nLen, 0.5f, 1f)
            push(x1, -0.5f, z1, cos(a1) / nLen, 0.5f / nLen, sin(a1) / nLen, 1f, 0f)
            push(x0, -0.5f, z0, cos(a0) / nLen, 0.5f / nLen, sin(a0) / nLen, 0f, 0f)

            push(0f, -0.5f, 0f, 0f, -1f, 0f, 0.5f, 0.5f)
            push(x0, -0.5f, z0, 0f, -1f, 0f, 0f, 0f)
            push(x1, -0.5f, z1, 0f, -1f, 0f, 1f, 0f)
        }
        return upload(list.toFloatArray())
    }

    fun createDiamond(): GlMesh {
        val list = ArrayList<Float>(8 * 3 * 8)
        fun tri(ax: Float, ay: Float, az: Float, bx: Float, by: Float, bz: Float, cx: Float, cy: Float, cz: Float) {
            val ux = bx - ax; val uy = by - ay; val uz = bz - az
            val vx = cx - ax; val vy = cy - ay; val vz = cz - az
            var nx = uy * vz - uz * vy
            var ny = uz * vx - ux * vz
            var nz = ux * vy - uy * vx
            val len = kotlin.math.sqrt(nx * nx + ny * ny + nz * nz).coerceAtLeast(0.0001f)
            nx /= len; ny /= len; nz /= len
            list.addAll(listOf(ax, ay, az, nx, ny, nz, 0.5f, 1f))
            list.addAll(listOf(bx, by, bz, nx, ny, nz, 0f, 0f))
            list.addAll(listOf(cx, cy, cz, nx, ny, nz, 1f, 0f))
        }
        val r = 0.5f
        val pts = listOf(r to 0f, 0f to r, -r to 0f, 0f to -r)
        for (i in 0 until 4) {
            val (x0, z0) = pts[i]
            val (x1, z1) = pts[(i + 1) % 4]
            tri(0f, 0.5f, 0f, x1, 0f, z1, x0, 0f, z0)
            tri(0f, -0.5f, 0f, x0, 0f, z0, x1, 0f, z1)
        }
        return upload(list.toFloatArray())
    }

    fun createSkyDome(): GlMesh {
        val s = 1f
        val v = floatArrayOf(
            -s, s, -s, 0f, 0f, 0f, 0f, 0f, -s, -s, -s, 0f, 0f, 0f, 0f, 0f, s, -s, -s, 0f, 0f, 0f, 0f, 0f,
            s, -s, -s, 0f, 0f, 0f, 0f, 0f, s, s, -s, 0f, 0f, 0f, 0f, 0f, -s, s, -s, 0f, 0f, 0f, 0f, 0f,
            -s, -s, s, 0f, 0f, 0f, 0f, 0f, -s, -s, -s, 0f, 0f, 0f, 0f, 0f, -s, s, -s, 0f, 0f, 0f, 0f, 0f,
            -s, s, -s, 0f, 0f, 0f, 0f, 0f, -s, s, s, 0f, 0f, 0f, 0f, 0f, -s, -s, s, 0f, 0f, 0f, 0f, 0f,
            s, -s, -s, 0f, 0f, 0f, 0f, 0f, s, -s, s, 0f, 0f, 0f, 0f, 0f, s, s, s, 0f, 0f, 0f, 0f, 0f,
            s, s, s, 0f, 0f, 0f, 0f, 0f, s, s, -s, 0f, 0f, 0f, 0f, 0f, s, -s, -s, 0f, 0f, 0f, 0f, 0f,
            -s, -s, s, 0f, 0f, 0f, 0f, 0f, -s, s, s, 0f, 0f, 0f, 0f, 0f, s, s, s, 0f, 0f, 0f, 0f, 0f,
            s, s, s, 0f, 0f, 0f, 0f, 0f, s, -s, s, 0f, 0f, 0f, 0f, 0f, -s, -s, s, 0f, 0f, 0f, 0f, 0f,
            -s, s, -s, 0f, 0f, 0f, 0f, 0f, s, s, -s, 0f, 0f, 0f, 0f, 0f, s, s, s, 0f, 0f, 0f, 0f, 0f,
            s, s, s, 0f, 0f, 0f, 0f, 0f, -s, s, s, 0f, 0f, 0f, 0f, 0f, -s, s, -s, 0f, 0f, 0f, 0f, 0f,
            -s, -s, -s, 0f, 0f, 0f, 0f, 0f, -s, -s, s, 0f, 0f, 0f, 0f, 0f, s, -s, -s, 0f, 0f, 0f, 0f, 0f,
            s, -s, -s, 0f, 0f, 0f, 0f, 0f, -s, -s, s, 0f, 0f, 0f, 0f, 0f, s, -s, s, 0f, 0f, 0f, 0f, 0f
        )
        return upload(v)
    }
}
