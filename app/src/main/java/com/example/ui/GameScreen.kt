package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.graphics.WarnetGLView
import com.example.model.PanelTab
import com.example.model.ScreenRoute

@Composable
fun WarnetLifeApp(viewModel: GameViewModel) {
    val state by viewModel.uiState.collectAsState()

    BackHandler(enabled = state.activePanel != PanelTab.NONE) {
        viewModel.openPanel(PanelTab.NONE)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (state.screen == ScreenRoute.MAIN_MENU) {
            MainMenuScreen(
                hasAutosave = state.hasAutosave,
                onNewGame = { viewModel.startNewGame() },
                onContinue = { viewModel.continueAutosave() },
                onOpenSettings = { viewModel.openPanel(PanelTab.SETTINGS) }
            )
            if (state.activePanel == PanelTab.SETTINGS) {
                ActivePanelDialog(
                    state = state,
                    viewModel = viewModel,
                    onClose = { viewModel.openPanel(PanelTab.NONE) }
                )
            }
        } else {
            WarnetGLView(
                stateProvider = { viewModel.engine.state },
                onLookDelta = { dx, dy -> viewModel.onLookDelta(dx, dy) },
                onMetrics = { viewModel.onMetrics(it) },
                modifier = Modifier.fillMaxSize()
            )

            HudOverlay(
                state = state,
                onMoveInput = { x, y ->
                    viewModel.moveInputX = x
                    viewModel.moveInputY = y
                },
                onSprintChange = { viewModel.sprintHeld = it },
                onJump = { viewModel.engine.jump() },
                onInteract = { viewModel.engine.triggerInteract() },
                onToggleCamera = { viewModel.engine.toggleCameraMode() },
                onOpenPanel = { viewModel.openPanel(it) },
                onDismissDialogue = { viewModel.dismissDialogue() }
            )

            if (state.activePanel != PanelTab.NONE) {
                ActivePanelDialog(
                    state = state,
                    viewModel = viewModel,
                    onClose = { viewModel.openPanel(PanelTab.NONE) }
                )
            }
        }
    }
}
