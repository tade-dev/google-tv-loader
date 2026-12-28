package dev.tade.gtvloader

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LoaderTimelineTest {
    @Test
    fun startsAsASingleYellowCircle() {
        val frame = LoaderTimeline.frameAt(0f)
        assertEquals(1, frame.blobs.size)
        assertEquals(GoogleTvLoaderDefaults.Yellow, frame.blobs.first().color)
    }

    @Test
    fun splitProducesIncomingColorAndCompanion() {
        val frame = LoaderTimeline.frameAt(LoaderTimeline.PhaseDurationMs * 0.20f)
        assertTrue(frame.blobs.size >= 2)
        assertTrue(frame.blobs.any { it.color == GoogleTvLoaderDefaults.Red })
        assertTrue(frame.blobs.any { it.color == GoogleTvLoaderDefaults.companion })
    }

    @Test
    fun firstOrbitMovesClockwiseFromTheTop() {
        val start = LoaderTimeline.frameAt(LoaderTimeline.PhaseDurationMs * 0.26f)
        val later = LoaderTimeline.frameAt(LoaderTimeline.PhaseDurationMs * 0.36f)
        val startBlob = start.blobs.first { it.color == GoogleTvLoaderDefaults.Red }
        val laterBlob = later.blobs.first { it.color == GoogleTvLoaderDefaults.Red }
        assertTrue(laterBlob.x > startBlob.x)
    }

    @Test
    fun secondOrbitMovesCounterClockwiseFromTheTop() {
        val phaseStart = LoaderTimeline.PhaseDurationMs.toFloat()
        val start = LoaderTimeline.frameAt(phaseStart + LoaderTimeline.PhaseDurationMs * 0.26f)
        val later = LoaderTimeline.frameAt(phaseStart + LoaderTimeline.PhaseDurationMs * 0.36f)
        val startBlob = start.blobs.first { it.color == GoogleTvLoaderDefaults.Blue }
        val laterBlob = later.blobs.first { it.color == GoogleTvLoaderDefaults.Blue }
        assertTrue(laterBlob.x < startBlob.x)
    }

    @Test
    fun thirdOrbitMovesClockwiseFromTheTop() {
        val phaseStart = LoaderTimeline.PhaseDurationMs * 2f
        val start = LoaderTimeline.frameAt(phaseStart + LoaderTimeline.PhaseDurationMs * 0.26f)
        val later = LoaderTimeline.frameAt(phaseStart + LoaderTimeline.PhaseDurationMs * 0.36f)
        val startBlob = start.blobs.first { it.color == GoogleTvLoaderDefaults.Green }
        val laterBlob = later.blobs.first { it.color == GoogleTvLoaderDefaults.Green }
        assertTrue(laterBlob.x > startBlob.x)
    }

    @Test
    fun fourthOrbitMovesCounterClockwiseFromTheTop() {
        val phaseStart = LoaderTimeline.PhaseDurationMs * 3f
        val start = LoaderTimeline.frameAt(phaseStart + LoaderTimeline.PhaseDurationMs * 0.26f)
        val later = LoaderTimeline.frameAt(phaseStart + LoaderTimeline.PhaseDurationMs * 0.36f)
        val startBlob = start.blobs.first { it.color == GoogleTvLoaderDefaults.Yellow }
        val laterBlob = later.blobs.first { it.color == GoogleTvLoaderDefaults.Yellow }
        assertTrue(laterBlob.x < startBlob.x)
    }

    @Test
    fun mergeKeepsCompanionBehindTheIncomingColor() {
        val frame = LoaderTimeline.frameAt(LoaderTimeline.PhaseDurationMs * 0.78f)
        assertTrue(frame.blobs.size >= 2)
        assertEquals(GoogleTvLoaderDefaults.companion, frame.blobs.first().color)
        assertEquals(GoogleTvLoaderDefaults.Red, frame.blobs.last().color)
    }

    @Test
    fun settleEndsOnTheIncomingColor() {
        val frame = LoaderTimeline.frameAt(LoaderTimeline.PhaseDurationMs * 0.99f)
        assertEquals(1, frame.blobs.size)
        assertEquals(GoogleTvLoaderDefaults.Red, frame.blobs.first().color)
    }
}
