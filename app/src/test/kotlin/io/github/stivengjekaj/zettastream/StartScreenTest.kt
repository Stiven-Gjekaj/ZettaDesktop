package io.github.stivengjekaj.zettastream

import io.github.stivengjekaj.zettastream.ui.LivePlayback
import io.github.stivengjekaj.zettastream.ui.Screen
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StartScreenTest {
    @Test
    fun aNormalStartOpensNoScreen() {
        assertNull(startScreen(null))
        assertNull(startScreen("other"))
    }

    @Test
    fun homeOpensHome() {
        assertEquals(Screen.Home, startScreen("home"))
    }

    @Test
    fun playOpensThePlayerWithTheLink() {
        val player = startScreen("play:https://a.example/x.m3u8") as Screen.Player
        assertEquals("https://a.example/x.m3u8", (player.playback as LivePlayback).channels.single().url)
    }
}
