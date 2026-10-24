package io.github.stivengjekaj.zettastream.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlayerErrorsTest {
    @Test
    fun aStreamReconnectsUpToTheLimit() {
        assertTrue(PlayerErrors.shouldRetry(0))
        assertFalse(PlayerErrors.shouldRetry(PlayerErrors.MAX_RETRIES))
    }

    @Test
    fun aStoppedStreamReconnectsThenSkipsThenGoesToTheNextSource() {
        assertEquals(PlayerErrors.MidStream.Reconnect, PlayerErrors.midStream(0, hasNextSource = true))
        assertEquals(PlayerErrors.MidStream.SkipAhead, PlayerErrors.midStream(1, hasNextSource = true))
        assertEquals(PlayerErrors.MidStream.Reconnect, PlayerErrors.midStream(2, hasNextSource = true))
        assertEquals(PlayerErrors.MidStream.NextSource, PlayerErrors.midStream(3, hasNextSource = true))
        assertEquals(PlayerErrors.MidStream.Stop, PlayerErrors.midStream(3, hasNextSource = false))
    }
}
