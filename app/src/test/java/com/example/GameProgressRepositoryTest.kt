package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.GameProgressRepository
import com.example.data.catalog.ToyCatalog
import com.example.data.local.PoppyTilesDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class GameProgressRepositoryTest {

    private lateinit var database: PoppyTilesDatabase
    private lateinit var repository: GameProgressRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, PoppyTilesDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = GameProgressRepository(database.poppyTilesDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `atomic stage completion unlocks next stage, preserves best stars, and reports toy status`() = runTest {
        repository.ensureInitialized()

        val initialProgress = repository.stageProgressMap.first()
        assertTrue(initialProgress[1]?.isUnlocked == true)
        assertFalse(initialProgress[2]?.isUnlocked == true)

        // Complete Stage 1 with 2 stars (60% hit ratio) before hatching toy
        val firstResult = repository.recordStageCompletion(stageNumber = 1, notesHit = 6, totalNotes = 10)
        assertFalse(firstResult.alreadyCollectedToy)
        assertEquals(2, firstResult.starsEarned)

        val afterStage1 = repository.stageProgressMap.first()
        assertTrue(afterStage1[1]?.isCompleted == true)
        assertEquals(2, afterStage1[1]?.starsEarned)
        assertTrue("Stage 2 must unlock atomically", afterStage1[2]?.isUnlocked == true)

        // Hatch Stage 1 toy
        val stage1Toy = ToyCatalog.byStage(1)
        val newlyHatched = repository.recordToyHatched(stage1Toy.id, stageNumber = 1)
        assertTrue(newlyHatched)
        val reHatched = repository.recordToyHatched(stage1Toy.id, stageNumber = 1)
        assertFalse(reHatched)

        // Replay Stage 1 with 1 star (lower than best 2 stars) -> keeps best 2 stars and reports alreadyCollectedToy = true
        val replayResult = repository.recordStageCompletion(stageNumber = 1, notesHit = 2, totalNotes = 10)
        assertTrue(replayResult.alreadyCollectedToy)
        assertEquals(1, replayResult.starsEarned)
        val afterReplay = repository.stageProgressMap.first()
        assertEquals(2, afterReplay[1]?.starsEarned)
    }

    @Test
    fun `sound preference persists reactively`() = runTest {
        assertTrue(repository.soundEnabled.first())
        repository.setSoundEnabled(false)
        assertFalse(repository.soundEnabled.first())
        repository.setSoundEnabled(true)
        assertTrue(repository.soundEnabled.first())
    }
}
