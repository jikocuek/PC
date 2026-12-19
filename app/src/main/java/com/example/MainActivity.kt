package com.example

import android.os.Bundle
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.ui.GameViewModel
import com.example.ui.WarnetLifeApp
import com.example.ui.theme.WarnetLifeTheme
import kotlin.math.abs

class MainActivity : ComponentActivity() {
    private val gameViewModel: GameViewModel by viewModels()
    private val pressedKeys = HashSet<Int>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WarnetLifeTheme {
                WarnetLifeApp(viewModel = gameViewModel)
            }
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        pressedKeys.add(keyCode)
        updateKeyboardMove()
        when (keyCode) {
            KeyEvent.KEYCODE_SPACE, KeyEvent.KEYCODE_BUTTON_A -> gameViewModel.engine.jump()
            KeyEvent.KEYCODE_E, KeyEvent.KEYCODE_BUTTON_X -> gameViewModel.engine.triggerInteract()
            KeyEvent.KEYCODE_C, KeyEvent.KEYCODE_BUTTON_Y -> gameViewModel.engine.toggleCameraMode()
            KeyEvent.KEYCODE_SHIFT_LEFT, KeyEvent.KEYCODE_SHIFT_RIGHT -> gameViewModel.sprintHeld = true
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent?): Boolean {
        pressedKeys.remove(keyCode)
        updateKeyboardMove()
        if (keyCode == KeyEvent.KEYCODE_SHIFT_LEFT || keyCode == KeyEvent.KEYCODE_SHIFT_RIGHT) {
            gameViewModel.sprintHeld = false
        }
        return super.onKeyUp(keyCode, event)
    }

    override fun onGenericMotionEvent(event: MotionEvent): Boolean {
        if ((event.source and InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK &&
            event.action == MotionEvent.ACTION_MOVE
        ) {
            val lx = event.getAxisValue(MotionEvent.AXIS_X)
            val ly = event.getAxisValue(MotionEvent.AXIS_Y)
            gameViewModel.moveInputX = if (abs(lx) > 0.14f) lx else 0f
            gameViewModel.moveInputY = if (abs(ly) > 0.14f) -ly else 0f

            val rx = event.getAxisValue(MotionEvent.AXIS_Z)
            val ry = event.getAxisValue(MotionEvent.AXIS_RZ)
            if (abs(rx) > 0.14f || abs(ry) > 0.14f) {
                gameViewModel.onLookDelta(rx * 16f, ry * 12f)
            }
            return true
        }
        return super.onGenericMotionEvent(event)
    }

    private fun updateKeyboardMove() {
        var mx = 0f
        var my = 0f
        if (KeyEvent.KEYCODE_A in pressedKeys || KeyEvent.KEYCODE_DPAD_LEFT in pressedKeys) mx -= 1f
        if (KeyEvent.KEYCODE_D in pressedKeys || KeyEvent.KEYCODE_DPAD_RIGHT in pressedKeys) mx += 1f
        if (KeyEvent.KEYCODE_W in pressedKeys || KeyEvent.KEYCODE_DPAD_UP in pressedKeys) my += 1f
        if (KeyEvent.KEYCODE_S in pressedKeys || KeyEvent.KEYCODE_DPAD_DOWN in pressedKeys) my -= 1f
        gameViewModel.moveInputX = mx
        gameViewModel.moveInputY = my
    }
}
