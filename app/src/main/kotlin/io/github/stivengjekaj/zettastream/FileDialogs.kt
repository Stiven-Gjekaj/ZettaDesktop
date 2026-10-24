package io.github.stivengjekaj.zettastream

import java.awt.FileDialog
import java.awt.Frame
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection
import java.io.File

/** Asks the viewer for a file to save, with [name] as the first choice. Null when the viewer cancels. */
fun chooseSaveFile(title: String, name: String): File? {
    val dialog = FileDialog(null as Frame?, title, FileDialog.SAVE).apply { file = name }
    dialog.isVisible = true
    return dialog.file?.let { File(dialog.directory, it) }
}

/** Asks the viewer for a file to open. Null when the viewer cancels. */
fun chooseOpenFile(title: String): File? {
    val dialog = FileDialog(null as Frame?, title, FileDialog.LOAD)
    dialog.isVisible = true
    return dialog.file?.let { File(dialog.directory, it) }
}

/** Puts [text] on the clipboard of the computer. */
fun copyToClipboard(text: String) {
    Toolkit.getDefaultToolkit().systemClipboard.setContents(StringSelection(text), null)
}
