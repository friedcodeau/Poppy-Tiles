package com.example

import com.example.audio.KpopTrackCatalog
import com.example.data.catalog.StageCatalog
import com.example.data.catalog.ToyCatalog
import com.example.model.StarCalculator
import com.example.model.ToyCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StageAndToyCatalogTest {

    @Test
    fun `catalog defines 10 progressive stages with valid lanes and accelerating speeds`() {
        val stages = StageCatalog.stages
        assertEquals(10, stages.size)

        stages.forEachIndexed { idx, stage ->
            val expectedStageNum = idx + 1
            assertEquals(expectedStageNum, stage.stageNumber)
            val expectedLanes = if (expectedStageNum <= 5) 3 else 4
            assertEquals("Stage $expectedStageNum lane count", expectedLanes, stage.laneCount)
            assertTrue("Stage $expectedStageNum should accelerate", stage.endFallSpeed > stage.startFallSpeed)
            assertTrue("Stage $expectedStageNum BPM should accelerate", stage.bpmEnd > stage.bpmStart)
            assertTrue("Stage $expectedStageNum must have notes", stage.notes.isNotEmpty())

            stage.notes.forEachIndexed { noteIdx, note ->
                assertTrue(
                    "Stage $expectedStageNum note $noteIdx lane ${note.lane} out of bounds for ${stage.laneCount}",
                    note.lane in 0 until stage.laneCount
                )
            }

            // Reward toy must match stage number
            val toy = ToyCatalog.byId(stage.rewardToyId)
            assertEquals(expectedStageNum, toy.stageNumber)
        }
    }

    @Test
    fun `toy catalog contains 5 cute animals and 5 kpop stars with unique ids`() {
        val toys = ToyCatalog.toys
        assertEquals(10, toys.size)
        assertEquals(10, toys.map { it.id }.distinct().size)
        assertEquals(5, toys.count { it.category == ToyCategory.CUTE_ANIMAL })
        assertEquals(5, toys.count { it.category == ToyCategory.KPOP_STAR })
        toys.forEach { toy ->
            assertTrue("Toy ${toy.id} needs signature jingle", toy.signatureJingle.size >= 4)
        }
    }

    @Test
    fun `kpop track catalog provides 10 distinct fast-paced stage tracks`() {
        assertEquals(10, KpopTrackCatalog.tracks.size)
        for (stageNum in 1..10) {
            val track = KpopTrackCatalog.forStage(stageNum)
            assertEquals(stageNum, track.stageNumber)
            assertTrue("Track $stageNum should be fast-paced (>=135 BPM)", track.baseBpmStart >= 135f)
            assertTrue("Track $stageNum should speed up", track.baseBpmEnd > track.baseBpmStart)
            assertEquals(4, track.chordRoots.size)
            assertEquals(4, track.chordThirds.size)
            assertEquals(32, track.leadOffsets.size)
            assertEquals(16, track.bassPattern.size)
        }
    }

    @Test
    fun `star calculator thresholds return 1, 2, or 3 stars accurately`() {
        assertEquals(3, StarCalculator.computeStars(10, 10))
        assertEquals(3, StarCalculator.computeStars(85, 100))
        assertEquals(2, StarCalculator.computeStars(84, 100))
        assertEquals(2, StarCalculator.computeStars(55, 100))
        assertEquals(1, StarCalculator.computeStars(54, 100))
        assertEquals(1, StarCalculator.computeStars(0, 100))
    }
}
