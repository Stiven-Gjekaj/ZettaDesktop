package io.github.stivengjekaj.zettastream.player

import com.sun.jna.NativeLibrary
import io.github.stivengjekaj.zettastream.diag.Diagnostics
import java.io.File

/**
 * Finds the copy of libvlc that a package of the app holds, in `vlc` of the resources folder.
 * libvlc finds its plugins next to itself. A start from the build has no copy, and the
 * player uses the VLC of the computer.
 */
object VlcLibrary {
    /** The folder with libvlc in [resources], or null when the package has no copy. */
    fun folder(resources: String?): File? {
        val dir = resources?.let { File(it, "vlc") } ?: return null
        val lib = listOf(File(dir, "lib"), dir).firstOrNull { d ->
            d.listFiles()?.any { it.name.startsWith("libvlc.") || it.name == "libvlc.dll" } == true
        }
        return lib
    }

    /** True when the package holds libvlc and the player can load it. */
    fun prepare(): Boolean {
        val lib = folder(System.getProperty("compose.application.resources.dir")) ?: return false
        return runCatching {
            NativeLibrary.addSearchPath("vlccore", lib.absolutePath)
            NativeLibrary.addSearchPath("libvlccore", lib.absolutePath)
            NativeLibrary.addSearchPath("vlc", lib.absolutePath)
            NativeLibrary.addSearchPath("libvlc", lib.absolutePath)
            // libvlc needs libvlccore. Load it first, so that the system finds it.
            runCatching { NativeLibrary.getInstance("vlccore") }
            NativeLibrary.getInstance("vlc")
            Diagnostics.log("Player", "libvlc from ${lib.absolutePath}")
            true
        }.getOrElse {
            Diagnostics.log("Player", "the libvlc of the package does not load", it)
            false
        }
    }
}
