package com.example.viewmodel

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.KpopTrackCatalog
import com.example.audio.PolyphonicSoundEngine
import com.example.data.catalog.StageCatalog
import com.example.model.SpeedTier
import com.example.model.StageDefinition
import com.example.ui.theme.LaneColors
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

enum class GamePhase {
    READY,
    PLAYING,
    PAUSED,
    MISSED_TILE,
    COUNTDOWN,
    STAGE_CLEAR
}

enum class TileState {
    FALLING,
    HIT,
    MISSED
}

data class ActiveTile(
    val id: Int,
    val lane: Int,
    val midiPitch: Int,
    val y: Float,
    val height: Float = 0.21f,
    val state: TileState = TileState.FALLING,
    val fadeProgress: Float = 0f
)

data class TapParticle(
    val id: Int,
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val color: Color,
    val size: Float,
    val life: Float = 1f,
    val isStar: Boolean = true
)

data class GameUiState(
    val stage: StageDefinition,
    val phase: GamePhase = GamePhase.READY,
    val tiles: List<ActiveTile> = emptyList(),
    val particles: List<TapParticle> = emptyList(),
    val laneFlashAlpha: List<Float> = List(stage.laneCount) { 0f },
    val progressFraction: Float = 0f,
    val speedTier: SpeedTier = SpeedTier.SLOW,
    val notesHit: Int = 0,
    val totalNotes: Int = stage.notes.size,
    val countdownNumber: Int = 0,
    val missedTileLane: Int? = null,
    val newLaneBannerTimer: Float = if (stage.stageNumber == 6) 3.0f else 0f
)

class GameSessionViewModel(
    stageNumber: Int,
    private val soundEngine: PolyphonicSoundEngine
) : ViewModel() {

    private val stage: StageDefinition = StageCatalog.byNumber(stageNumber)

    private val _uiState = MutableStateFlow(buildInitialState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var songBeat = 0f
    private var nextNoteIndex = 1 // Index 0 is pre-spawned for immediate welcoming tap
    private var resolvedNotesCount = 0
    private var nextParticleId = 1
    private var stageClearEmitted = false
    private var countdownJob: Job? = null

    private fun kpopBgmBpmForProgress(progress: Float): Float {
        val track = KpopTrackCatalog.forStage(stage.stageNumber)
        return lerp(track.baseBpmStart, track.baseBpmEnd, progress)
    }

    private fun buildInitialState(): GameUiState {
        val firstNote = stage.notes.first()
        val starterTile = ActiveTile(
            id = 0,
            lane = firstNote.lane.coerceIn(0, stage.laneCount - 1),
            midiPitch = firstNote.midiPitch,
            y = 0.34f
        )
        return GameUiState(
            stage = stage,
            phase = GamePhase.READY,
            tiles = listOf(starterTile),
            particles = emptyList(),
            laneFlashAlpha = List(stage.laneCount) { 0f },
            progressFraction = 0f,
            speedTier = SpeedTier.SLOW,
            notesHit = 0,
            totalNotes = stage.notes.size,
            countdownNumber = 0,
            missedTileLane = null,
            newLaneBannerTimer = if (stage.stageNumber == 6) 3.2f else 0f
        )
    }

    fun restart() {
        countdownJob?.cancel()
        soundEngine.stopKpopBgm()
        songBeat = 0f
        nextNoteIndex = 1
        resolvedNotesCount = 0
        stageClearEmitted = false
        _uiState.value = buildInitialState()
    }

    fun pause() {
        countdownJob?.cancel()
        soundEngine.pauseKpopBgm()
        _uiState.update { state ->
            if (state.phase == GamePhase.PLAYING || state.phase == GamePhase.COUNTDOWN) {
                state.copy(phase = GamePhase.PAUSED, countdownNumber = 0)
            } else {
                state
            }
        }
    }

    fun resume() {
        val current = _uiState.value
        if (current.phase == GamePhase.PAUSED) {
            soundEngine.startKpopBgm(
                stageNumber = stage.stageNumber,
                bpm = kpopBgmBpmForProgress(current.progressFraction),
                speedTier = current.speedTier,
                resetPattern = false
            )
            _uiState.update { it.copy(phase = GamePhase.PLAYING) }
        }
    }

    fun continueAfterMiss() {
        val current = _uiState.value
        if (current.phase != GamePhase.MISSED_TILE) return

        countdownJob?.cancel()

        // Remove the missed tile and count it as resolved so the stage finishes cleanly
        val missedCount = current.tiles.count { it.state == TileState.MISSED }
        resolvedNotesCount += missedCount
        val remaining = current.tiles.filter { it.state != TileState.MISSED }

        // Give fair breathing room: gently lift any remaining falling tiles near the bottom
        val lowestFallingY = remaining
            .filter { it.state == TileState.FALLING }
            .maxOfOrNull { it.y }
        val liftAmount = if (lowestFallingY != null && lowestFallingY > 0.54f) {
            lowestFallingY - 0.50f
        } else {
            0f
        }
        val adjustedTiles = if (liftAmount > 0f) {
            remaining.map { tile ->
                if (tile.state == TileState.FALLING) {
                    tile.copy(y = (tile.y - liftAmount).coerceAtLeast(-0.20f))
                } else {
                    tile
                }
            }
        } else {
            remaining
        }

        val updatedProgress = (resolvedNotesCount.toFloat() / stage.notes.size.coerceAtLeast(1))
            .coerceIn(0f, 1f)

        _uiState.value = current.copy(
            phase = GamePhase.COUNTDOWN,
            tiles = adjustedTiles,
            missedTileLane = null,
            countdownNumber = 3,
            progressFraction = updatedProgress,
            speedTier = computeSpeedTier(updatedProgress)
        )

        countdownJob = viewModelScope.launch {
            soundEngine.playCountdownTick(3)
            delay(650L)
            _uiState.update { it.copy(countdownNumber = 2) }
            soundEngine.playCountdownTick(2)
            delay(650L)
            _uiState.update { it.copy(countdownNumber = 1) }
            soundEngine.playCountdownTick(1)
            delay(650L)
            soundEngine.playCountdownTick(0)

            val latest = _uiState.value
            val allSpawned = nextNoteIndex >= stage.notes.size
            val noLiveTiles = latest.tiles.none { it.state == TileState.FALLING }
            if (allSpawned && noLiveTiles && !stageClearEmitted) {
                triggerStageClear()
            } else {
                soundEngine.startKpopBgm(
                    stageNumber = stage.stageNumber,
                    bpm = kpopBgmBpmForProgress(latest.progressFraction),
                    speedTier = latest.speedTier,
                    resetPattern = false
                )
                _uiState.update { it.copy(phase = GamePhase.PLAYING, countdownNumber = 0) }
            }
        }
    }

    fun stopMusicOnExit() {
        countdownJob?.cancel()
        soundEngine.stopKpopBgm()
    }

    override fun onCleared() {
        super.onCleared()
        countdownJob?.cancel()
        soundEngine.stopKpopBgm()
    }

    fun onLaneTapped(laneIndex: Int) {
        val current = _uiState.value
        if (current.phase != GamePhase.READY && current.phase != GamePhase.PLAYING) return
        val safeLane = laneIndex.coerceIn(0, stage.laneCount - 1)

        // On READY, tapping starter tile (or any lane) launches the fast-paced K-pop soundtrack!
        if (current.phase == GamePhase.READY) {
            soundEngine.startKpopBgm(
                stageNumber = stage.stageNumber,
                bpm = kpopBgmBpmForProgress(0f),
                speedTier = SpeedTier.SLOW,
                resetPattern = true
            )
            val starter = current.tiles.firstOrNull()
            if (starter != null && starter.lane == safeLane) {
                hitTile(starter, safeLane, startPlaying = true)
            } else {
                soundEngine.playEmptyLanePlink(safeLane)
                _uiState.update { state ->
                    state.copy(
                        phase = GamePhase.PLAYING,
                        laneFlashAlpha = state.laneFlashAlpha.mapIndexed { idx, a ->
                            if (idx == safeLane) 0.55f else a
                        }
                    )
                }
            }
            return
        }

        // Find the lowest tappable falling tile in this lane
        val candidate = current.tiles
            .filter {
                it.lane == safeLane &&
                    it.state == TileState.FALLING &&
                    it.y + it.height >= 0.0f && it.y <= 0.96f
            }
            .maxByOrNull { it.y }

        if (candidate != null) {
            hitTile(candidate, safeLane, startPlaying = false)
        } else {
            // Stray tap on an empty lane does NOT trigger miss—only gentle plink feedback
            soundEngine.playEmptyLanePlink(safeLane)
            val laneCenterX = (safeLane + 0.5f) / stage.laneCount
            val laneColor = LaneColors[safeLane % LaneColors.size].first
            val softSparks = spawnParticles(laneCenterX, 0.78f, laneColor, count = 4)
            _uiState.update { state ->
                state.copy(
                    particles = (state.particles + softSparks).takeLast(60),
                    laneFlashAlpha = state.laneFlashAlpha.mapIndexed { idx, a ->
                        if (idx == safeLane) 0.40f else a
                    }
                )
            }
        }
    }

    private fun hitTile(tile: ActiveTile, lane: Int, startPlaying: Boolean) {
        soundEngine.playTileClickPopChime(tile.midiPitch, stage.genre)
        resolvedNotesCount += 1
        val laneCenterX = (lane + 0.5f) / stage.laneCount
        val tileCenterY = (tile.y + tile.height * 0.5f).coerceIn(0.1f, 0.9f)
        val laneColor = LaneColors[lane % LaneColors.size].first
        val burst = spawnParticles(laneCenterX, tileCenterY, laneColor, count = 11)

        _uiState.update { state ->
            val updatedTiles = state.tiles.map {
                if (it.id == tile.id) it.copy(state = TileState.HIT, fadeProgress = 0.01f) else it
            }
            val newHits = state.notesHit + 1
            val progress = (resolvedNotesCount.toFloat() / state.totalNotes.coerceAtLeast(1))
                .coerceIn(0f, 1f)
            state.copy(
                phase = if (startPlaying) GamePhase.PLAYING else state.phase,
                tiles = updatedTiles,
                particles = (state.particles + burst).takeLast(70),
                laneFlashAlpha = state.laneFlashAlpha.mapIndexed { idx, a ->
                    if (idx == lane) 0.85f else a
                },
                notesHit = newHits,
                progressFraction = progress,
                speedTier = computeSpeedTier(progress)
            )
        }
    }

    fun stepFrame(dtSecondsRaw: Float) {
        val dt = dtSecondsRaw.coerceIn(0f, 0.05f)
        val current = _uiState.value
        if (current.phase != GamePhase.PLAYING) {
            if (current.phase == GamePhase.STAGE_CLEAR && current.particles.isNotEmpty()) {
                _uiState.update { it.copy(particles = advanceParticles(it.particles, dt)) }
            }
            return
        }

        val progress = current.progressFraction
        val currentChartBpm = lerp(stage.bpmStart, stage.bpmEnd, progress)
        val currentFallSpeed = lerp(stage.startFallSpeed, stage.endFallSpeed, progress)

        // Smoothly accelerate tempo and intensity (Warm-Up -> Groove! -> Super Star!)
        soundEngine.updateKpopBgmDynamic(
            bpm = kpopBgmBpmForProgress(progress),
            speedTier = current.speedTier
        )

        // Advance note spawn clock
        songBeat += (currentChartBpm / 60f) * dt

        val newTiles = current.tiles.toMutableList()
        val newParticles = advanceParticles(current.particles, dt).toMutableList()

        // Spawn upcoming notes
        while (nextNoteIndex < stage.notes.size) {
            val note = stage.notes[nextNoteIndex]
            val spawnBeat = (note.beatOffset - 1.2f).coerceAtLeast(0f)
            if (songBeat >= spawnBeat) {
                newTiles.add(
                    ActiveTile(
                        id = nextNoteIndex,
                        lane = note.lane.coerceIn(0, stage.laneCount - 1),
                        midiPitch = note.midiPitch,
                        y = -0.22f
                    )
                )
                nextNoteIndex += 1
            } else {
                break
            }
        }

        // Advance falling tiles & detect if any untapped tile slips past the bottom edge
        var missedTile: ActiveTile? = null
        val survivingTiles = mutableListOf<ActiveTile>()
        for (tile in newTiles) {
            when (tile.state) {
                TileState.FALLING -> {
                    val nextY = tile.y + currentFallSpeed * dt
                    if (nextY >= 0.89f && missedTile == null) {
                        val flagged = tile.copy(y = 0.89f, state = TileState.MISSED)
                        missedTile = flagged
                        survivingTiles.add(flagged)
                    } else {
                        survivingTiles.add(tile.copy(y = nextY))
                    }
                }
                TileState.HIT -> {
                    val nextFade = tile.fadeProgress + dt * 3.6f
                    if (nextFade < 1f) {
                        survivingTiles.add(tile.copy(fadeProgress = nextFade))
                    }
                }
                TileState.MISSED -> survivingTiles.add(tile)
            }
        }

        val nextFlashes = current.laneFlashAlpha.map { (it - dt * 3.2f).coerceAtLeast(0f) }
        val nextLaneBannerTimer = (current.newLaneBannerTimer - dt).coerceAtLeast(0f)

        // If a tile slipped past the bottom -> immediately pause & show Retry / Continue!
        if (missedTile != null) {
            soundEngine.pauseKpopBgm()
            soundEngine.playMissOops()
            _uiState.value = current.copy(
                phase = GamePhase.MISSED_TILE,
                tiles = survivingTiles,
                particles = newParticles.takeLast(80),
                laneFlashAlpha = nextFlashes,
                missedTileLane = missedTile.lane,
                newLaneBannerTimer = nextLaneBannerTimer
            )
            return
        }

        val updatedProgress = (resolvedNotesCount.toFloat() / stage.notes.size.coerceAtLeast(1))
            .coerceIn(0f, 1f)
        val allSpawned = nextNoteIndex >= stage.notes.size
        val noLiveTilesLeft = survivingTiles.none { it.state == TileState.FALLING }
        val clearedNow = allSpawned && noLiveTilesLeft && !stageClearEmitted

        if (clearedNow) {
            for (i in 0 until 4) {
                val color = LaneColors[i % LaneColors.size].first
                newParticles.addAll(spawnParticles(0.2f + i * 0.2f, 0.45f, color, count = 10))
            }
            _uiState.value = current.copy(
                tiles = survivingTiles,
                particles = newParticles.takeLast(80),
                laneFlashAlpha = nextFlashes,
                progressFraction = 1f,
                speedTier = computeSpeedTier(1f),
                newLaneBannerTimer = nextLaneBannerTimer
            )
            triggerStageClear()
            return
        }

        _uiState.value = current.copy(
            tiles = survivingTiles,
            particles = newParticles.takeLast(80),
            laneFlashAlpha = nextFlashes,
            progressFraction = updatedProgress,
            speedTier = computeSpeedTier(updatedProgress),
            newLaneBannerTimer = nextLaneBannerTimer
        )
    }

    private fun triggerStageClear() {
        stageClearEmitted = true
        soundEngine.stopKpopBgm()
        soundEngine.playStageClearFanfare()
        _uiState.update { state ->
            state.copy(
                phase = GamePhase.STAGE_CLEAR,
                progressFraction = 1f,
                countdownNumber = 0,
                missedTileLane = null
            )
        }
    }

    private fun spawnParticles(x: Float, y: Float, baseColor: Color, count: Int): List<TapParticle> {
        val accents = listOf(baseColor, Color(0xFFFFD166), Color.White, Color(0xFFFF75A5))
        return List(count) { idx ->
            val angle = (2.0 * PI * idx / count) + Random.nextDouble(-0.25, 0.25)
            val speed = Random.nextFloat() * 0.36f + 0.16f
            TapParticle(
                id = nextParticleId++,
                x = x,
                y = y,
                vx = (cos(angle) * speed).toFloat(),
                vy = (sin(angle) * speed - 0.18f).toFloat(),
                color = accents[idx % accents.size],
                size = Random.nextFloat() * 10f + 8f,
                life = 1f,
                isStar = idx % 2 == 0
            )
        }
    }

    private fun advanceParticles(particles: List<TapParticle>, dt: Float): List<TapParticle> {
        return particles.mapNotNull { p ->
            val nextLife = p.life - dt * 1.65f
            if (nextLife <= 0f) null
            else p.copy(
                x = p.x + p.vx * dt,
                y = p.y + p.vy * dt,
                vy = p.vy + 0.55f * dt,
                life = nextLife
            )
        }
    }

    private fun computeSpeedTier(progress: Float): SpeedTier = when {
        progress < 0.35f -> SpeedTier.SLOW
        progress < 0.72f -> SpeedTier.MEDIUM
        else -> SpeedTier.FAST
    }

    private fun lerp(start: Float, end: Float, fraction: Float): Float =
        start + (end - start) * fraction.coerceIn(0f, 1f)

    class Factory(
        private val stageNumber: Int,
        private val soundEngine: PolyphonicSoundEngine
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return GameSessionViewModel(stageNumber, soundEngine) as T
        }
    }
}
