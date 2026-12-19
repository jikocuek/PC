package com.example.graphics

import android.opengl.GLSurfaceView
import android.view.MotionEvent
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.example.model.GameUiState
import com.example.model.RenderMetrics

@Composable
fun WarnetGLView(
    stateProvider: () -> GameUiState,
    onLookDelta: (dx: Float, dy: Float) -> Unit,
    onMetrics: (RenderMetrics) -> Unit,
    modifier: Modifier = Modifier
) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            object : GLSurfaceView(context) {
                private var lastX = 0f
                private var lastY = 0f
                private var dragging = false

                init {
                    setEGLContextClientVersion(3)
                    preserveEGLContextOnPause = true
                    setRenderer(WarnetGLRenderer(context.applicationContext, stateProvider, onMetrics))
                    renderMode = RENDERMODE_CONTINUOUSLY
                }

                override fun onTouchEvent(event: MotionEvent): Boolean {
                    when (event.actionMasked) {
                        MotionEvent.ACTION_DOWN -> {
                            lastX = event.x
                            lastY = event.y
                            dragging = true
                            return true
                        }
                        MotionEvent.ACTION_MOVE -> {
                            if (dragging) {
                                val dx = event.x - lastX
                                val dy = event.y - lastY
                                lastX = event.x
                                lastY = event.y
                                onLookDelta(dx, dy)
                            }
                            return true
                        }
                        MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                            dragging = false
                            return true
                        }
                    }
                    return super.onTouchEvent(event)
                }
            }
        }
    )
}
