package io.github.stivengjekaj.zettastream.diag

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Keeps the last events of the player, the torrent engine, and the addons in
 * memory. Settings shows them, so that the viewer can find a fault.
 * Nothing goes to a server, and nothing goes to a file.
 */
object Diagnostics {
    const val MAX_LINES = 500

    private val lines = ArrayDeque<String>()
    private val time = SimpleDateFormat("HH:mm:ss", Locale.ROOT)

    /**
     * Only a start with `-Dzetta.debug=true` also writes to the console. A normal start keeps
     * the lines in memory only, because they hold the links of the streams.
     */
    @Volatile var toConsole = System.getProperty("zetta.debug") == "true"

    @Synchronized
    fun log(tag: String, message: String, error: Throwable? = null) {
        val reason = error?.let { " (${it.javaClass.simpleName}: ${it.message})" }.orEmpty()
        lines.addLast("${time.format(Date())} $tag: $message$reason")
        while (lines.size > MAX_LINES) lines.removeFirst()
        if (toConsole) System.err.println("Z$tag: $message$reason")
    }

    @Synchronized
    fun lines(): List<String> = lines.toList()

    @Synchronized
    fun clear() = lines.clear()
}
