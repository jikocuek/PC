package com.example.graphics

import android.content.Context
import android.opengl.GLES30
import java.io.BufferedReader
import java.io.InputStreamReader
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Lightweight Wavefront .OBJ loader for OpenGL ES 3.0.
 * Supports drop-in external CC0 assets placed inside app/src/main/assets/models/<name>.obj
 * (from Quaternius, Kenney, Poly Haven, or OpenGameArt).
 */
object ObjModelLoader {

    fun loadFromAssets(context: Context, assetPath: String): GlMesh? {
        return try {
            context.assets.open(assetPath).use { stream ->
                val positions = ArrayList<FloatArray>()
                val normals = ArrayList<FloatArray>()
                val uvs = ArrayList<FloatArray>()
                val vertices = ArrayList<Float>()

                val reader = BufferedReader(InputStreamReader(stream))
                reader.forEachLine { raw ->
                    val line = raw.trim()
                    if (line.isEmpty() || line.startsWith("#")) return@forEachLine
                    val parts = line.split(Regex("\\s+"))
                    when (parts[0]) {
                        "v" -> if (parts.size >= 4) {
                            positions.add(floatArrayOf(parts[1].toFloat(), parts[2].toFloat(), parts[3].toFloat()))
                        }
                        "vt" -> if (parts.size >= 3) {
                            uvs.add(floatArrayOf(parts[1].toFloat(), 1f - parts[2].toFloat()))
                        }
                        "vn" -> if (parts.size >= 4) {
                            normals.add(floatArrayOf(parts[1].toFloat(), parts[2].toFloat(), parts[3].toFloat()))
                        }
                        "f" -> if (parts.size >= 4) {
                            val face = parts.drop(1)
                            // Fan triangulate polygons (quads / n-gons)
                            for (i in 1 until face.size - 1) {
                                appendFaceVertex(face[0], positions, normals, uvs, vertices)
                                appendFaceVertex(face[i], positions, normals, uvs, vertices)
                                appendFaceVertex(face[i + 1], positions, normals, uvs, vertices)
                            }
                        }
                    }
                }
                if (vertices.isEmpty()) return null
                uploadInterleaved(vertices.toFloatArray())
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun appendFaceVertex(
        token: String,
        pos: List<FloatArray>,
        nrm: List<FloatArray>,
        uv: List<FloatArray>,
        out: MutableList<Float>
    ) {
        val segs = token.split("/")
        val pi = segs[0].toIntOrNull()?.let { if (it < 0) pos.size + it else it - 1 } ?: return
        val p = pos.getOrNull(pi) ?: return
        val ti = segs.getOrNull(1)?.toIntOrNull()?.let { if (it < 0) uv.size + it else it - 1 }
        val t = if (ti != null) uv.getOrNull(ti) else null
        val ni = segs.getOrNull(2)?.toIntOrNull()?.let { if (it < 0) nrm.size + it else it - 1 }
        val n = if (ni != null) nrm.getOrNull(ni) else null

        out.add(p[0]); out.add(p[1]); out.add(p[2])
        out.add(n?.get(0) ?: 0f); out.add(n?.get(1) ?: 1f); out.add(n?.get(2) ?: 0f)
        out.add(t?.get(0) ?: 0f); out.add(t?.get(1) ?: 0f)
    }

    private fun uploadInterleaved(data: FloatArray): GlMesh {
        val bb = ByteBuffer.allocateDirect(data.size * 4).order(ByteOrder.nativeOrder())
        val fb = bb.asFloatBuffer()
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
}
