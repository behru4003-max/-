package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GameProgressRepository
import com.example.game.GameEngine
import com.example.game.HudState
import com.example.game.SavedGameProgress
import com.example.game.SoundEngine
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = GameProgressRepository(application.applicationContext)
    private val soundEngine = SoundEngine()

    val engine = GameEngine(
        sound = soundEngine,
        onPersist = { progress -> persistProgress(progress) }
    )

    val hudState: StateFlow<HudState> = engine.hudState

    init {
        viewModelScope.launch {
            val saved = repository.load()
            engine.applySavedProgress(saved)
        }
    }

    fun saveNow() {
        persistProgress(engine.snapshotProgress())
    }

    private fun persistProgress(progress: SavedGameProgress) {
        viewModelScope.launch {
            repository.save(progress)
        }
    }

    override fun onCleared() {
        soundEngine.release()
        super.onCleared()
    }
}
