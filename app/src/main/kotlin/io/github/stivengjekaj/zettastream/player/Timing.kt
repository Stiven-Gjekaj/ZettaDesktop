package io.github.stivengjekaj.zettastream.player

import java.util.Locale

/**
 * The timing that the viewer sets in the player. A positive subtitle delay shows the
 * subtitles later. A positive audio delay plays the sound later than the picture.
 */
class Timing {
    @Volatile var subtitleDelayMs = 0L
    @Volatile var audioDelayMs = 0L

    companion object {
        const val SUBTITLE_STEP = 250L
        const val SUBTITLE_LIMIT = 30_000L
        const val AUDIO_STEP = 50L
        const val AUDIO_LIMIT = 2_000L

        /** The next value after one step, kept inside the limit. */
        fun step(current: Long, direction: Int, step: Long, limit: Long): Long =
            (current + direction * step).coerceIn(-limit, limit)

        /** A delay for the options panel, such as "+1.25 s" or "None". */
        fun label(ms: Long): String = when {
            ms == 0L -> "None"
            else -> String.format(Locale.ROOT, "%+.2f s", ms / 1000.0).replace(".00 s", " s").replace(Regex("""(\.\d)0 s$"""), "$1 s")
        }
    }
}
