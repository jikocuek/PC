package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.WarnetAudioEngine
import com.example.core.GameEngine
import com.example.model.*
import com.example.save.SaveManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val audio = WarnetAudioEngine()
    private val saveManager = SaveManager(application)
    val engine = GameEngine(audio)

    private val _uiState = MutableStateFlow(
        engine.state.copy(
            hasAutosave = saveManager.hasAutosave(),
            saveSlots = saveManager.getSlotMetas()
        )
    )
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    @Volatile var moveInputX: Float = 0f
    @Volatile var moveInputY: Float = 0f
    @Volatile var sprintHeld: Boolean = false

    private var latestMetrics = RenderMetrics()

    init {
        engine.onRequestAutosave = { st ->
            saveManager.saveAutosave(st)
            syncUiState()
        }
        audio.startAmbience()

        viewModelScope.launch {
            var lastNs = System.nanoTime()
            while (isActive) {
                val now = System.nanoTime()
                val dt = ((now - lastNs) / 1_000_000_000.0).toFloat().coerceIn(0.008f, 0.05f)
                lastNs = now
                engine.tick(dt, moveInputX, moveInputY, sprintHeld)
                syncUiState()
                delay(16L)
            }
        }
    }

    private fun syncUiState() {
        _uiState.value = engine.state.copy(
            metrics = latestMetrics,
            hasAutosave = saveManager.hasAutosave(),
            saveSlots = saveManager.getSlotMetas()
        )
    }

    fun onMetrics(metrics: RenderMetrics) {
        latestMetrics = metrics
    }

    fun startNewGame() {
        engine.resetNewGame()
        syncUiState()
    }

    fun continueAutosave() {
        val loaded = saveManager.loadAutosave(engine.createInitialState())
        if (loaded != null) {
            engine.loadGameState(loaded)
        } else {
            engine.resetNewGame()
        }
        syncUiState()
    }

    fun saveManualSlot(slot: Int) {
        val ok = saveManager.saveSlot(slot, engine.state)
        engine.pushNotif(
            if (ok) "Berhasil simpan ke Slot $slot (JSON)." else "Gagal menyimpan Slot $slot.",
            if (ok) 0xFF00E676L else 0xFFFF4D5AL
        )
        syncUiState()
    }

    fun loadManualSlot(slot: Int) {
        val loaded = saveManager.loadSlot(slot, engine.createInitialState())
        if (loaded != null) {
            engine.loadGameState(loaded)
            audio.playDoor()
        } else {
            engine.pushNotif("Slot $slot masih kosong.", 0xFFFFB300L)
        }
        syncUiState()
    }

    fun openPanel(tab: PanelTab) {
        engine.updateState { it.copy(activePanel = tab) }
        audio.playClick()
        syncUiState()
    }

    fun returnToMainMenu() {
        saveManager.saveAutosave(engine.state)
        engine.updateState { it.copy(screen = ScreenRoute.MAIN_MENU, activePanel = PanelTab.NONE) }
        syncUiState()
    }

    fun dismissDialogue() {
        engine.updateState { it.copy(activeDialogue = null) }
        audio.playClick()
        syncUiState()
    }

    fun onLookDelta(dx: Float, dy: Float) {
        engine.rotateCamera(dx, dy)
    }

    override fun onCleared() {
        super.onCleared()
        saveManager.saveAutosave(engine.state)
        audio.stopAmbience()
    }
}
