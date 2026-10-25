package io.github.stivengjekaj.zettastream.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VideoFrameTest {
    private fun parts(argb: Int) = Triple(argb shr 16 and 0xFF, argb shr 8 and 0xFF, argb and 0xFF)

    @Test
    fun theLimitsOfTheRangeAreBlackAndWhite() {
        assertEquals(Triple(0, 0, 0), parts(VideoFrame.argb(16, 128, 128, hd = true)))
        assertEquals(Triple(255, 255, 255), parts(VideoFrame.argb(235, 128, 128, hd = true)))
    }

    @Test
    fun aValueOutsideTheRangeStaysInside() {
        assertEquals(Triple(0, 0, 0), parts(VideoFrame.argb(0, 128, 128, hd = false)))
        assertEquals(Triple(255, 255, 255), parts(VideoFrame.argb(255, 128, 128, hd = false)))
    }

    @Test
    fun hdRedComesBackAsRed() {
        // Pure red in BT.709 limited range is Y 63, U 102, V 240.
        val (r, g, b) = parts(VideoFrame.argb(63, 102, 240, hd = true))
        assertTrue("$r $g $b", r >= 250 && g <= 4 && b <= 4)
    }

    @Test
    fun sdRedComesBackAsRed() {
        // Pure red in BT.601 limited range is Y 81, U 90, V 240.
        val (r, g, b) = parts(VideoFrame.argb(81, 90, 240, hd = false))
        assertTrue("$r $g $b", r >= 250 && g <= 4 && b <= 4)
    }
}
