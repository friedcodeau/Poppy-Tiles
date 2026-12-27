package com.example

import com.example.audio.SoundController
import com.example.model.SongGenre
import com.example.model.SpeedTier
import com.example.viewmodel.GamePhase
import com.example.viewmodel.GameSessionViewModel
import com.example.viewmodel.TileState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private class FakeSoundController : SoundController {
    var bgmStarts = 0
    var bgmPauses = 0
    var bgmStops = 0
    var tilePopChimes = 0
    var emptyPlinks = 0
    var missOopsCount = 0
    val countdownTicks = mutableListOf<Int>()
    var stageClearFanfares = 0
    var released = false

    override fun start() = Unit
    override fun setSoundEnabled(enabled: Boolean) = Unit
    override fun startKpopBgm(stageNumber: Int, bpm: Float, speedTier: SpeedTier, resetPattern: Boolean) {
        bgmStarts++
    }
    override fun updateKpopBgmDynamic(bpm: Float, speedTier: SpeedTier) = Unit
    override fun pauseKpopBgm() { bgmPauses++ }
    override fun stopKpopBgm() { bgmStops++ }
    override fun playTileClickPopChime(lane: Int, laneCount: Int, genre: SongGenre) { tilePopChimes++ }
    override fun playEmptyLanePlink(lane: Int) { emptyPlinks++ }
    override fun playMissOops() { missOopsCount++ }
    override fun playCountdownTick(number: Int) { countdownTicks.add(number) }
    override fun playEggCrack(crackStage: Int) = Unit
    override fun playStageClearFanfare() { stageClearFanfares++ }
    override fun playEggHatchCelebration(signatureJingle: List<Int>) = Unit
    override fun playToyJingle(midiNotes: List<Int>) = Unit
    override fun release() { released = true }
}

@OptIn(ExperimentalCoroutinesApi::class)
class GameSessionViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `tapping starter tile starts K-pop BGM, plays pop-chime, and enters PLAYING`() = runTest {
        val sound = FakeSoundController()
        val vm = GameSessionViewModel(stageNumber = 1, soundEngine = sound)

        assertEquals(GamePhase.READY, vm.hudState.value.phase)
        val starterLane = vm.boardState.tiles.first().lane

        vm.onLaneTapped(starterLane)

        assertEquals(GamePhase.PLAYING, vm.hudState.value.phase)
        assertEquals(1, vm.hudState.value.notesHit)
        assertEquals(1, sound.bgmStarts)
        assertEquals(1, sound.tilePopChimes)
    }

    @Test
    fun `tapping empty lane plays gentle plink without pausing game`() = runTest {
        val sound = FakeSoundController()
        val vm = GameSessionViewModel(stageNumber = 1, soundEngine = sound)
        val starterLane = vm.boardState.tiles.first().lane
        vm.onLaneTapped(starterLane)

        val emptyLane = (starterLane + 1) % vm.hudState.value.stage.laneCount
        vm.onLaneTapped(emptyLane)

        assertEquals(GamePhase.PLAYING, vm.hudState.value.phase)
        assertEquals(1, sound.emptyPlinks)
        assertEquals(0, sound.missOopsCount)
    }

    @Test
    fun `slipping past bottom pauses with MISSED_TILE and continue runs 3-2-1 countdown`() = runTest {
        val sound = FakeSoundController()
        val vm = GameSessionViewModel(stageNumber = 1, soundEngine = sound, countdownStepDelayMs = 100L)

        // Start game without hitting starter tile by tapping an adjacent lane
        val starterLane = vm.boardState.tiles.first().lane
        vm.onLaneTapped((starterLane + 1) % 3)
        assertEquals(GamePhase.PLAYING, vm.hudState.value.phase)

        // Advance frames until the untapped starter tile slips past bottom (>= 0.89f)
        repeat(120) {
            if (vm.hudState.value.phase == GamePhase.PLAYING) {
                vm.stepFrame(0.04f)
            }
        }

        assertEquals(GamePhase.MISSED_TILE, vm.hudState.value.phase)
        assertNotNull(vm.hudState.value.missedTileLane)
        assertEquals(1, sound.bgmPauses)
        assertEquals(1, sound.missOopsCount)

        // Tap Continue -> should clear missed tile and run 3 -> 2 -> 1 -> PLAYING
        vm.continueAfterMiss()
        runCurrent()
        assertEquals(GamePhase.COUNTDOWN, vm.hudState.value.phase)
        assertEquals(3, vm.hudState.value.countdownNumber)
        assertNull(vm.hudState.value.missedTileLane)
        assertTrue(vm.boardState.tiles.none { it.state == TileState.MISSED })

        advanceTimeBy(100L)
        runCurrent()
        assertEquals(2, vm.hudState.value.countdownNumber)

        advanceTimeBy(100L)
        runCurrent()
        assertEquals(1, vm.hudState.value.countdownNumber)

        advanceTimeBy(100L)
        runCurrent()
        assertEquals(GamePhase.PLAYING, vm.hudState.value.phase)
        assertEquals(0, vm.hudState.value.countdownNumber)
        assertEquals(listOf(3, 2, 1, 0), sound.countdownTicks)
        assertEquals(2, sound.bgmStarts)
    }

    @Test
    fun `restart stops music and returns cleanly to READY`() = runTest {
        val sound = FakeSoundController()
        val vm = GameSessionViewModel(stageNumber = 6, soundEngine = sound)
        val starterLane = vm.boardState.tiles.first().lane
        vm.onLaneTapped(starterLane)
        assertEquals(GamePhase.PLAYING, vm.hudState.value.phase)

        vm.restart()

        assertEquals(GamePhase.READY, vm.hudState.value.phase)
        assertEquals(0, vm.hudState.value.notesHit)
        assertEquals(1, sound.bgmStops)
        assertEquals(1, vm.boardState.tiles.size)
        assertTrue(vm.hudState.value.showNewLaneBanner)
    }
}
