package io.github.stivengjekaj.zettastream.remote

import androidx.compose.ui.input.key.Key
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RemoteKeysTest {
    @Test
    fun theMenuKeyAndZeroOpenTheMenu() {
        assertEquals(RemoteAction.ToggleMenu, RemoteKeys.global(Key.Menu))
        assertEquals(RemoteAction.ToggleMenu, RemoteKeys.global(Key.Zero))
        assertEquals(RemoteAction.ToggleMenu, RemoteKeys.global(Key.NumPad0))
    }

    @Test
    fun theNumberKeysGoToTheScreens() {
        assertEquals(
            listOf(RemoteAction.Home, RemoteAction.Search, RemoteAction.Library, RemoteAction.LiveTv, RemoteAction.Settings),
            listOf(Key.One, Key.Two, Key.Three, Key.Four, Key.Five).map { RemoteKeys.global(it) },
        )
    }

    @Test
    fun lettersDoTheWorkOfTheColourButtons() {
        assertEquals(
            listOf(RemoteAction.Watchlist, RemoteAction.Watched, RemoteAction.Sources, RemoteAction.Filter),
            listOf(Key.W, Key.V, Key.S, Key.F).map { RemoteKeys.global(it) },
        )
    }

    @Test
    fun inThePlayerTheNumberKeysGoToAPercent() {
        assertEquals(50, RemoteKeys.percentOf(RemoteKeys.player(Key.Five)!!))
        assertEquals(90, RemoteKeys.percentOf(RemoteKeys.player(Key.NumPad9)!!))
        assertNull(RemoteKeys.percentOf(RemoteAction.PlayPause))
    }

    @Test
    fun inThePlayerTheSpecialKeysHaveTheirActions() {
        assertEquals(RemoteAction.PlayPause, RemoteKeys.player(Key.Spacebar))
        assertEquals(RemoteAction.Subtitles, RemoteKeys.player(Key.C))
        assertEquals(RemoteAction.AudioTrack, RemoteKeys.player(Key.A))
        assertEquals(RemoteAction.SkipIntro, RemoteKeys.player(Key.J))
        assertEquals(RemoteAction.Next, RemoteKeys.player(Key.MediaNext))
        assertEquals(RemoteAction.FullScreen, RemoteKeys.player(Key.F11))
    }

    @Test
    fun theDirectionKeysHaveNoActionHere() {
        assertNull(RemoteKeys.global(Key.DirectionLeft))
        assertNull(RemoteKeys.player(Key.Enter))
    }

    @Test
    fun escapeGoesBack() {
        assertTrue(RemoteKeys.isBack(Key.Escape))
        assertFalse(RemoteKeys.isBack(Key.Backspace))
    }
}
