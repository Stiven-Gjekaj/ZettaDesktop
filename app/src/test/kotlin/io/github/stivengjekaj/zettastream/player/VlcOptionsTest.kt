package io.github.stivengjekaj.zettastream.player

import io.github.stivengjekaj.zettastream.settings.SubtitleBackground
import io.github.stivengjekaj.zettastream.settings.SubtitleColor
import io.github.stivengjekaj.zettastream.settings.SubtitleEdge
import io.github.stivengjekaj.zettastream.settings.SubtitleFont
import io.github.stivengjekaj.zettastream.settings.SubtitleSize
import io.github.stivengjekaj.zettastream.settings.ViewerSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VlcOptionsTest {
    @Test
    fun theSubtitleStyleBecomesPlayerOptions() {
        val settings = ViewerSettings(
            subtitleSize = SubtitleSize.Large,
            subtitleColor = SubtitleColor.Yellow,
            subtitleBackground = SubtitleBackground.Medium,
            subtitleEdge = SubtitleEdge.None,
        )
        val options = VlcOptions.player(settings, "Linux")
        assertTrue("--sub-text-scale=130" in options)
        assertTrue("--freetype-color=${0xFFE14D}" in options)
        assertTrue("--freetype-background-opacity=128" in options)
        assertTrue("--freetype-outline-thickness=0" in options)
        assertFalse(options.any { it.startsWith("--freetype-font=") })
    }

    @Test
    fun eachSystemGetsAFontThatItHas() {
        assertEquals("Menlo", VlcOptions.font(SubtitleFont.Mono, "Mac OS X"))
        assertEquals("Arial", VlcOptions.font(SubtitleFont.Sans, "Windows 11"))
        assertEquals("DejaVu Serif", VlcOptions.font(SubtitleFont.Serif, "Linux"))
        assertNull(VlcOptions.font(SubtitleFont.Default, "Linux"))
    }

    @Test
    fun aBoldFontAddsTheBoldOption() {
        assertTrue("--freetype-bold" in VlcOptions.player(ViewerSettings(subtitleFont = SubtitleFont.Bold), "Linux"))
    }

    @Test
    fun onlyTheUserAgentAndTheReferrerGoToVlc() {
        val options = VlcOptions.media(
            mapOf("user-agent" to "UA", "Referer" to "https://a.example/", "Origin" to "https://a.example"),
            torrent = false,
            settings = ViewerSettings(),
        )
        assertTrue(":http-user-agent=UA" in options)
        assertTrue(":http-referrer=https://a.example/" in options)
        assertFalse(options.any { it.contains("Origin") })
    }

    @Test
    fun aTorrentKeepsMoreVideoReady() {
        assertTrue(":network-caching=6000" in VlcOptions.media(emptyMap(), torrent = true, settings = ViewerSettings()))
        assertTrue(":network-caching=2500" in VlcOptions.media(emptyMap(), torrent = false, settings = ViewerSettings()))
    }

    @Test
    fun theSubtitleLanguageCountsOnlyWhenSubtitlesAreOn() {
        val off = VlcOptions.media(emptyMap(), false, ViewerSettings(subtitlesOn = false, subtitleLanguage = "en"))
        val on = VlcOptions.media(emptyMap(), false, ViewerSettings(subtitlesOn = true, subtitleLanguage = "en"))
        assertFalse(off.any { it.startsWith(":sub-language") })
        assertTrue(":sub-language=en" in on)
    }
}
