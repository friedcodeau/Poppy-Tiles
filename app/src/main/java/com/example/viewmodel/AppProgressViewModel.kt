package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.PolyphonicSoundEngine
import com.example.audio.SoundController
import com.example.data.GameProgressRepository
import com.example.data.catalog.StageCatalog
import com.example.data.catalog.ToyCatalog
import com.example.data.local.CollectedToyEntity
import com.example.data.local.StageProgressEntity
import com.example.model.StageDefinition
import com.example.model.ToyDefinition
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AppProgressUiState(
    val stages: List<StageDefinition> = StageCatalog.stages,
    val stageProgress: Map<Int, StageProgressEntity> = mapOf(
        1 to StageProgressEntity(
            stageNumber = 1,
            isUnlocked = true,
            isCompleted = false,
            starsEarned = 0,
            bestHits = 0
        )
    ),
    val collectedToys: Map<String, CollectedToyEntity> = emptyMap(),
    val soundEnabled: Boolean = true
) {
    val collectedCount: Int get() = collectedToys.size
    val totalToys: Int get() = ToyCatalog.toys.size

    val nextPlayableStage: Int
        get() {
            val firstUncompleted = stages.firstOrNull { stage ->
                val progress = stageProgress[stage.stageNumber]
                (stage.stageNumber == 1 || progress?.isUnlocked == true) &&
                    progress?.isCompleted != true
            }
            return firstUncompleted?.stageNumber ?: stages.last().stageNumber
        }

    val allStagesCompleted: Boolean
        get() = stages.all { stageProgress[it.stageNumber]?.isCompleted == true }

    fun isStageUnlocked(stageNumber: Int): Boolean {
        if (stageNumber == 1) return true
        return stageProgress[stageNumber]?.isUnlocked == true
    }

    fun isToyCollected(toyId: String): Boolean = collectedToys.containsKey(toyId)
}

/**
 * Owns the app-wide [SoundController] lifecycle so audio survives screen rotations and
 * configuration changes cleanly, and releases AudioTrack resources in [onCleared].
 */
class AppProgressViewModel(
    private val repository: GameProgressRepository,
    val soundEngine: SoundController
) : ViewModel() {

    val uiState: StateFlow<AppProgressUiState> = combine(
        repository.stageProgressMap,
        repository.collectedToysMap,
        repository.soundEnabled.onEach { enabled ->
            soundEngine.setSoundEnabled(enabled)
        }
    ) { progressMap, toysMap, soundOn ->
        val mergedProgress = if (progressMap.containsKey(1)) {
            progressMap
        } else {
            progressMap + (1 to StageProgressEntity(1, isUnlocked = true, isCompleted = false, starsEarned = 0, bestHits = 0))
        }
        AppProgressUiState(
            stages = StageCatalog.stages,
            stageProgress = mergedProgress,
            collectedToys = toysMap,
            soundEnabled = soundOn
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AppProgressUiState()
    )

    init {
        soundEngine.start()
        viewModelScope.launch {
            repository.ensureInitialized()
        }
    }

    fun toggleSound() {
        val nextValue = !uiState.value.soundEnabled
        soundEngine.setSoundEnabled(nextValue)
        viewModelScope.launch {
            repository.setSoundEnabled(nextValue)
        }
    }

    fun onStageCompleted(
        stageNumber: Int,
        notesHit: Int,
        totalNotes: Int,
        onSaved: (alreadyCollectedToy: Boolean) -> Unit
    ) {
        viewModelScope.launch {
            val result = repository.recordStageCompletion(stageNumber, notesHit, totalNotes)
            onSaved(result.alreadyCollectedToy)
        }
    }

    fun onEggHatched(stageNumber: Int, onResult: (isNewlyHatched: Boolean) -> Unit) {
        val toy = ToyCatalog.byStage(stageNumber)
        soundEngine.playEggHatchCelebration(toy.signatureJingle)
        viewModelScope.launch {
            val isNew = repository.recordToyHatched(toy.id, stageNumber)
            onResult(isNew)
        }
    }

    fun playToyInteraction(toy: ToyDefinition) {
        soundEngine.playToyJingle(toy.signatureJingle)
        viewModelScope.launch {
            repository.recordToyInteraction(toy.id)
        }
    }

    override fun onCleared() {
        super.onCleared()
        soundEngine.release()
    }

    class Factory(
        private val repository: GameProgressRepository,
        private val soundEngineFactory: () -> SoundController = { PolyphonicSoundEngine() }
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AppProgressViewModel(repository, soundEngineFactory()) as T
        }
    }
}
