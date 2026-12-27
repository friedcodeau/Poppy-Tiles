package com.example.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.KpopTrackCatalog
import com.example.audio.SoundController
import com.example.data.catalog.StageCatalog
import com.example.model.SpeedTier
import com.example.model.StageDefinition
import com.example.model.StarCalculator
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

class ActiveTile(
    val id: Int,
    val lane: Int,
    val midiPitch: Int,
    var y: Float,
    val height: Float = 0.21f,
    var state: TileState = TileState.FALLING,
    var fadeProgress: Float = 0f
)

class TapParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val color: Color,
    val size: Float,
    var life: Float = 1f,
    val isStar: Boolean = true
)

/**
 * Low-frequency discrete HUD state collected at screen level.
 * Never emitted on normal 60-120fps tile-fall frames, keeping top bars and overlays recomposition-free.
 */
data class GameHudState(
    val stage: StageDefinition,
    val phase: GamePhase = GamePhase.READY,
    val progressFraction: Float = 0f,
    val speedTier: SpeedTier = SpeedTier.SLOW,
    val notesHit: Int = 0,
    val totalNotes: Int = stage.notes.size,
    val earnedStars: Int = 3,
    val countdownNumber: Int = 0,
    val missedTileLane: Int? = null,
    val showNewLaneBanner: Boolean = stage.stageNumber == 6
)

/**
 * High-frequency canvas board state mutated in place on the main frame loop and read
 * exclusively inside [PianoLanesCanvas]'s Canvas draw scope via [frameVersion].
 */
class GameBoardState(laneCount: Int) {
    val tiles: MutableList<ActiveTile> = ArrayList(24)
    val particles: MutableList<TapParticle> = ArrayList(80)
    val laneFlashAlpha: FloatArray = FloatArray(laneCount)
    var missedTileLane: Int? = null

    var frameVersion by mutableLongStateOf(0L)
        private set

    fun invalidateFrame() {
        frameVersion++
    }
}

class GameSessionViewModel(
    stageNumber: Int,
    private val soundEngine: SoundController,
    private val countdownStepDelayMs: Long = 650L
) : ViewModel() {

    private val stage: StageDefinition = StageCatalog.byNumber(stageNumber)

    private val _hudState = MutableStateFlow(buildInitialHudState())
    val hudState: StateFlow<GameHudState> = _hudState.asStateFlow()

    val boardState: GameBoardState = GameBoardState(stage.laneCount)

    private var songBeat = 0f
    private var nextNoteIndex = 1 // Index 0 is pre-spawned as welcoming starter tile
    private var resolvedNotesCount = 0
    private var newLaneBannerRemainingSec = if (stage.stageNumber == 6) 3.2f else 0f
    private var stageClearEmitted = false
    private var countdownJob: Job? = null

    init {
        resetBoardStarterTile()
    }

    private fun kpopBgmBpmForProgress(progress: Float): Float {
        val track = KpopTrackCatalog.forStage(stage.stageNumber)
        return lerp(track.baseBpmStart, track.baseBpmEnd, progress)
    }

    private fun buildInitialHudState(): GameHudState {
        return GameHudState(
            stage = stage,
            phase = GamePhase.READY,
            progressFraction = 0f,
            speedTier = SpeedTier.SLOW,
            notesHit = 0,
            totalNotes = stage.notes.size,
            earnedStars = 3,
            countdownNumber = 0,
            missedTileLane = null,
            showNewLaneBanner = stage.stageNumber == 6
        )
    }

    private fun resetBoardStarterTile() {
        boardState.tiles.clear()
        boardState.particles.clear()
        boardState.laneFlashAlpha.fill(0f)
        boardState.missedTileLane = null

        val firstNote = stage.notes.first()
        boardState.tiles.add(
            ActiveTile(
                id = 0,
                lane = firstNote.lane.coerceIn(0, stage.laneCount - 1),
                midiPitch = firstNote.midiPitch,
                y = 0.34f
            )
        )
        boardState.invalidateFrame()
    }

    fun restart() {
        countdownJob?.cancel()
        soundEngine.stopKpopBgm()
        songBeat = 0f
        nextNoteIndex = 1
        resolvedNotesCount = 0
        newLaneBannerRemainingSec = if (stage.stageNumber == 6) 3.2f else 0f
        stageClearEmitted = false
        _hudState.value = buildInitialHudState()
        resetBoardStarterTile()
    }

    fun pause() {
        countdownJob?.cancel()
        soundEngine.pauseKpopBgm()
        _hudState.update { state ->
            if (state.phase == GamePhase.PLAYING || state.phase == GamePhase.COUNTDOWN) {
                state.copy(phase = GamePhase.PAUSED, countdownNumber = 0)
            } else {
                state
            }
        }
    }

    fun resume() {
        val current = _hudState.value
        if (current.phase == GamePhase.PAUSED) {
            soundEngine.startKpopBgm(
                stageNumber = stage.stageNumber,
                bpm = kpopBgmBpmForProgress(current.progressFraction),
                speedTier = current.speedTier,
                resetPattern = false
            )
            _hudState.update { it.copy(phase = GamePhase.PLAYING) }
        }
    }

    fun continueAfterMiss() {
        val current = _hudState.value
        if (current.phase != GamePhase.MISSED_TILE) return

        countdownJob?.cancel()

        // Remove missed tile(s) and count them as resolved so the stage still finishes cleanly
        var missedCount = 0
        val iter = boardState.tiles.iterator()
        while (iter.hasNext()) {
            if (iter.next().state == TileState.MISSED) {
                iter.remove()
                missedCount++
            }
        }
        resolvedNotesCount += missedCount
        boardState.missedTileLane = null

        // Fair breathing room: gently lift remaining falling tiles near the bottom edge
        var lowestFallingY = -1f
        for (tile in boardState.tiles) {
            if (tile.state == TileState.FALLING && tile.y > lowestFallingY) {
                lowestFallingY = tile.y
            }
        }
        if (lowestFallingY > 0.54f) {
            val liftAmount = lowestFallingY - 0.50f
            for (tile in boardState.tiles) {
                if (tile.state == TileState.FALLING) {
                    tile.y = (tile.y - liftAmount).coerceAtLeast(-0.20f)
                }
            }
        }
        boardState.invalidateFrame()

        val updatedProgress = (resolvedNotesCount.toFloat() / stage.notes.size.coerceAtLeast(1))
            .coerceIn(0f, 1f)

        _hudState.value = current.copy(
            phase = GamePhase.COUNTDOWN,
            missedTileLane = null,
            countdownNumber = 3,
            progressFraction = updatedProgress,
            speedTier = computeSpeedTier(updatedProgress),
            earnedStars = StarCalculator.computeStars(current.notesHit, stage.notes.size)
        )

        countdownJob = viewModelScope.launch {
            soundEngine.playCountdownTick(3)
            delay(countdownStepDelayMs)
            _hudState.update { it.copy(countdownNumber = 2) }
            soundEngine.playCountdownTick(2)
            delay(countdownStepDelayMs)
            _hudState.update { it.copy(countdownNumber = 1) }
            soundEngine.playCountdownTick(1)
            delay(countdownStepDelayMs)
            soundEngine.playCountdownTick(0)

            val latest = _hudState.value
            val allSpawned = nextNoteIndex >= stage.notes.size
            val noLiveTiles = boardState.tiles.none { it.state == TileState.FALLING }
            if (allSpawned && noLiveTiles && !stageClearEmitted) {
                triggerStageClear()
            } else {
                soundEngine.startKpopBgm(
                    stageNumber = stage.stageNumber,
                    bpm = kpopBgmBpmForProgress(latest.progressFraction),
                    speedTier = latest.speedTier,
                    resetPattern = false
                )
                _hudState.update { it.copy(phase = GamePhase.PLAYING, countdownNumber = 0) }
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
        val current = _hudState.value
        if (current.phase != GamePhase.READY && current.phase != GamePhase.PLAYING) return
        val safeLane = laneIndex.coerceIn(0, stage.laneCount - 1)

        if (current.phase == GamePhase.READY) {
            soundEngine.startKpopBgm(
                stageNumber = stage.stageNumber,
                bpm = kpopBgmBpmForProgress(0f),
                speedTier = SpeedTier.SLOW,
                resetPattern = true
            )
            val starter = boardState.tiles.firstOrNull()
            if (starter != null && starter.lane == safeLane) {
                hitTile(starter, safeLane, startPlaying = true)
            } else {
                soundEngine.playEmptyLanePlink(safeLane)
                boardState.laneFlashAlpha[safeLane] = 0.55f
                boardState.invalidateFrame()
                _hudState.update { it.copy(phase = GamePhase.PLAYING) }
            }
            return
        }

        // Find the lowest tappable falling tile in this lane
        var candidate: ActiveTile? = null
        for (tile in boardState.tiles) {
            if (
                tile.lane == safeLane &&
                tile.state == TileState.FALLING &&
                tile.y + tile.height >= 0.0f &&
                tile.y <= 0.96f
            ) {
                if (candidate == null || tile.y > candidate.y) {
                    candidate = tile
                }
            }
        }

        if (candidate != null) {
            hitTile(candidate, safeLane, startPlaying = false)
        } else {
            // Stray tap on an empty lane is forgiving—harmonized soft plink, no miss pause
            soundEngine.playEmptyLanePlink(safeLane)
            val laneCenterX = (safeLane + 0.5f) / stage.laneCount
            val laneColor = LaneColors[safeLane % LaneColors.size].first
            addParticles(laneCenterX, 0.78f, laneColor, count = 4)
            boardState.laneFlashAlpha[safeLane] = 0.40f
            boardState.invalidateFrame()
        }
    }

    private fun hitTile(tile: ActiveTile, lane: Int, startPlaying: Boolean) {
        soundEngine.playTileClickPopChime(lane, stage.laneCount, stage.genre)
        resolvedNotesCount += 1
        tile.state = TileState.HIT
        tile.fadeProgress = 0.01f

        val laneCenterX = (lane + 0.5f) / stage.laneCount
        val tileCenterY = (tile.y + tile.height * 0.5f).coerceIn(0.1f, 0.9f)
        val laneColor = LaneColors[lane % LaneColors.size].first
        addParticles(laneCenterX, tileCenterY, laneColor, count = 11)
        boardState.laneFlashAlpha[lane] = 0.85f
        boardState.invalidateFrame()

        _hudState.update { state ->
            val newHits = state.notesHit + 1
            val progress = (resolvedNotesCount.toFloat() / state.totalNotes.coerceAtLeast(1))
                .coerceIn(0f, 1f)
            state.copy(
                phase = if (startPlaying) GamePhase.PLAYING else state.phase,
                notesHit = newHits,
                progressFraction = progress,
                speedTier = computeSpeedTier(progress),
                earnedStars = StarCalculator.computeStars(newHits, state.totalNotes)
            )
        }
    }

    fun stepFrame(dtSecondsRaw: Float) {
        val dt = dtSecondsRaw.coerceIn(0f, 0.05f)
        val current = _hudState.value
        if (current.phase != GamePhase.PLAYING) {
            if (current.phase == GamePhase.STAGE_CLEAR && boardState.particles.isNotEmpty()) {
                advanceParticlesInPlace(dt)
                boardState.invalidateFrame()
            }
            return
        }

        val progress = current.progressFraction
        val currentChartBpm = lerp(stage.bpmStart, stage.bpmEnd, progress)
        val currentFallSpeed = lerp(stage.startFallSpeed, stage.endFallSpeed, progress)

        soundEngine.updateKpopBgmDynamic(
            bpm = kpopBgmBpmForProgress(progress),
            speedTier = current.speedTier
        )

        songBeat += (currentChartBpm / 60f) * dt

        // Spawn upcoming notes in place
        while (nextNoteIndex < stage.notes.size) {
            val note = stage.notes[nextNoteIndex]
            val spawnBeat = (note.beatOffset - 1.2f).coerceAtLeast(0f)
            if (songBeat >= spawnBeat) {
                boardState.tiles.add(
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

        // Advance tiles in place and detect any untapped tile slipping past the bottom
        var missedTile: ActiveTile? = null
        val tileIter = boardState.tiles.iterator()
        while (tileIter.hasNext()) {
            val tile = tileIter.next()
            when (tile.state) {
                TileState.FALLING -> {
                    val nextY = tile.y + currentFallSpeed * dt
                    if (nextY >= 0.89f && missedTile == null) {
                        tile.y = 0.89f
                        tile.state = TileState.MISSED
                        missedTile = tile
                    } else {
                        tile.y = nextY
                    }
                }
                TileState.HIT -> {
                    tile.fadeProgress += dt * 3.6f
                    if (tile.fadeProgress >= 1f) {
                        tileIter.remove()
                    }
                }
                TileState.MISSED -> Unit
            }
        }

        advanceParticlesInPlace(dt)

        for (i in boardState.laneFlashAlpha.indices) {
            val alpha = boardState.laneFlashAlpha[i]
            if (alpha > 0f) {
                boardState.laneFlashAlpha[i] = (alpha - dt * 3.2f).coerceAtLeast(0f)
            }
        }

        if (newLaneBannerRemainingSec > 0f) {
            newLaneBannerRemainingSec = (newLaneBannerRemainingSec - dt).coerceAtLeast(0f)
            if (newLaneBannerRemainingSec == 0f && current.showNewLaneBanner) {
                _hudState.update { it.copy(showNewLaneBanner = false) }
            }
        }

        if (missedTile != null) {
            boardState.missedTileLane = missedTile.lane
            boardState.invalidateFrame()
            soundEngine.pauseKpopBgm()
            soundEngine.playMissOops()
            _hudState.update { state ->
                state.copy(
                    phase = GamePhase.MISSED_TILE,
                    missedTileLane = missedTile.lane
                )
            }
            return
        }

        val allSpawned = nextNoteIndex >= stage.notes.size
        val noLiveTilesLeft = boardState.tiles.none { it.state == TileState.FALLING }
        if (allSpawned && noLiveTilesLeft && !stageClearEmitted) {
            for (i in 0 until 4) {
                val color = LaneColors[i % LaneColors.size].first
                addParticles(0.2f + i * 0.2f, 0.45f, color, count = 10)
            }
            boardState.invalidateFrame()
            triggerStageClear()
            return
        }

        // Only invalidates the Canvas draw phase—zero HUD StateFlow emission!
        boardState.invalidateFrame()
    }

    private fun triggerStageClear() {
        stageClearEmitted = true
        soundEngine.stopKpopBgm()
        soundEngine.playStageClearFanfare()
        _hudState.update { state ->
            state.copy(
                phase = GamePhase.STAGE_CLEAR,
                progressFraction = 1f,
                speedTier = SpeedTier.FAST,
                earnedStars = StarCalculator.computeStars(state.notesHit, state.totalNotes),
                countdownNumber = 0,
                missedTileLane = null
            )
        }
    }

    private fun addParticles(x: Float, y: Float, baseColor: Color, count: Int) {
        val accents = listOf(baseColor, Color(0xFFFFD166), Color.White, Color(0xFFFF75A5))
        for (idx in 0 until count) {
            val angle = (2.0 * PI * idx / count) + Random.nextDouble(-0.25, 0.25)
            val speed = Random.nextFloat() * 0.36f + 0.16f
            boardState.particles.add(
                TapParticle(
                    x = x,
                    y = y,
                    vx = (cos(angle) * speed).toFloat(),
                    vy = (sin(angle) * speed - 0.18f).toFloat(),
                    color = accents[idx % accents.size],
                    size = Random.nextFloat() * 10f + 8f,
                    life = 1f,
                    isStar = idx % 2 == 0
                )
            )
        }
        while (boardState.particles.size > 80) {
            boardState.particles.removeAt(0)
        }
    }

    private fun advanceParticlesInPlace(dt: Float) {
        val iter = boardState.particles.iterator()
        while (iter.hasNext()) {
            val p = iter.next()
            p.life -= dt * 1.65f
            if (p.life <= 0f) {
                iter.remove()
            } else {
                p.x += p.vx * dt
                p.y += p.vy * dt
                p.vy += 0.55f * dt
            }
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
        private val soundEngine: SoundController
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return GameSessionViewModel(stageNumber, soundEngine) as T
        }
    }
}
