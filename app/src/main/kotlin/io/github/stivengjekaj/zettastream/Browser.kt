package io.github.stivengjekaj.zettastream

import java.awt.Desktop
import java.net.URI

/** Opens a link in the web browser of the computer. False when the system cannot. */
fun openInBrowser(url: String): Boolean = runCatching {
    val desktop = Desktop.getDesktop()
    if (!desktop.isSupported(Desktop.Action.BROWSE)) return false
    desktop.browse(URI(url))
}.isSuccess
