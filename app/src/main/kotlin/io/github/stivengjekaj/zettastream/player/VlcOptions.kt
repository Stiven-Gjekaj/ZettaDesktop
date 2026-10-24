package io.github.stivengjekaj.zettastream.player

import io.github.stivengjekaj.zettastream.settings.SubtitleEdge
import io.github.stivengjekaj.zettastream.settings.SubtitleFont
import io.github.stivengjekaj.zettastream.settings.ViewerSettings

/**
 * The options that libvlc gets. VLC draws the subtitles into the video, so the subtitle style of
 * the viewer becomes options of the player. A change of style starts a new player.
 */
object VlcOptions {
    /** The options of the player for [settings] on the system [os]. */
    fun player(settings: ViewerSettings, os: String): List<String> = buildList {
        add("--quiet")
        add("--no-video-title-show")
        add("--no-osd")
        // The app chooses the subtitle files. VLC must not add files that it finds next to the video.
        add("--no-sub-autodetect-file")
        add("--sub-text-scale=${(settings.subtitleSize.scale * 100).toInt()}")
        add("--freetype-color=${settings.subtitleColor.argb and 0xFFFFFF}")
        add("--freetype-background-color=0")
        add("--freetype-background-opacity=${settings.subtitleBackground.alpha}")
        addAll(edge(settings.subtitleEdge))
        font(settings.subtitleFont, os)?.let { add("--freetype-font=$it") }
        if (settings.subtitleFont == SubtitleFont.Bold) add("--freetype-bold")
    }

    private fun edge(edge: SubtitleEdge): List<String> = when (edge) {
        SubtitleEdge.None -> listOf("--freetype-outline-thickness=0", "--freetype-shadow-opacity=0")
        SubtitleEdge.Outline -> listOf("--freetype-outline-thickness=4", "--freetype-outline-color=0", "--freetype-shadow-opacity=0")
        SubtitleEdge.Shadow -> listOf(
            "--freetype-outline-thickness=0", "--freetype-shadow-color=0", "--freetype-shadow-opacity=192",
            "--freetype-shadow-distance=0.08", "--freetype-shadow-angle=-45",
        )
        SubtitleEdge.Raised -> listOf(
            "--freetype-outline-thickness=2", "--freetype-outline-color=0", "--freetype-shadow-color=0",
            "--freetype-shadow-opacity=128", "--freetype-shadow-distance=0.04", "--freetype-shadow-angle=-45",
        )
    }

    /** A font that each system has. Null keeps the font of VLC. */
    fun font(font: SubtitleFont, os: String): String? {
        val o = os.lowercase()
        val (sans, serif, mono) = when {
            o.startsWith("mac") -> Triple("Helvetica Neue", "Times New Roman", "Menlo")
            o.startsWith("windows") -> Triple("Arial", "Times New Roman", "Consolas")
            else -> Triple("DejaVu Sans", "DejaVu Serif", "DejaVu Sans Mono")
        }
        return when (font) {
            SubtitleFont.Default -> null
            SubtitleFont.Sans, SubtitleFont.Bold -> sans
            SubtitleFont.Serif -> serif
            SubtitleFont.Mono -> mono
        }
    }

    /**
     * The options of one stream. VLC sends only the user agent and the referrer of the headers.
     * [HeaderProxy] sends the others.
     * A torrent keeps more video ready, because its speed changes more.
     */
    fun media(headers: Map<String, String>, torrent: Boolean, settings: ViewerSettings): List<String> = buildList {
        add(":network-caching=${if (torrent) 6_000 else 2_500}")
        headers.entries.firstOrNull { it.key.equals("User-Agent", ignoreCase = true) }?.let { add(":http-user-agent=${it.value}") }
        headers.entries.firstOrNull { it.key.equals("Referer", ignoreCase = true) }?.let { add(":http-referrer=${it.value}") }
        if (settings.audioLanguage.isNotBlank()) add(":audio-language=${settings.audioLanguage}")
        if (settings.subtitlesOn && settings.subtitleLanguage.isNotBlank()) add(":sub-language=${settings.subtitleLanguage}")
    }
}
