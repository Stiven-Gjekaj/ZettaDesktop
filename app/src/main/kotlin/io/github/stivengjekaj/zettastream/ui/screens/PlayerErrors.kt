package io.github.stivengjekaj.zettastream.ui.screens

/**
 * Tells the viewer in plain words why a stream does not play. VLC gives no reason with an
 * error, so the steps follow only the number of tries.
 */
object PlayerErrors {
    /** The number of reconnects in a row, with no playback between them. */
    const val MAX_RETRIES = 3

    /** A stream that never played reconnects a few times, because a slow server often drops one request. */
    fun shouldRetry(retries: Int): Boolean = retries < MAX_RETRIES

    /** What the player does when a stream that played stops with an error. */
    enum class MidStream { Reconnect, SkipAhead, NextSource, Stop }

    /** Good playback this far past a fault ends the count of tries. */
    const val RECOVERED_MS = 30_000L

    /** The jump past damaged data in the middle of a video. */
    const val SKIP_MS = 5_000L

    /**
     * A stream that played and then stops: first the player reconnects at the same position.
     * Damaged data stops it again at the same place, so the second try jumps [SKIP_MS] ahead.
     * Then it reconnects up to [MAX_RETRIES] tries, and then the next source continues at the
     * same position.
     */
    fun midStream(retries: Int, hasNextSource: Boolean): MidStream = when {
        retries == 1 -> MidStream.SkipAhead
        retries < MAX_RETRIES -> MidStream.Reconnect
        hasNextSource -> MidStream.NextSource
        else -> MidStream.Stop
    }

    /** The message for a stream that played and then stopped. */
    const val MID_STREAM = "The stream stopped and does not come back."

    /** The message for a stream that does not start. */
    const val NO_START = "This stream does not play. The link can be old, the server can refuse it, or it is not a video."
}
