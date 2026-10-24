package io.github.stivengjekaj.zettastream.torrent

import java.io.File
import java.io.IOException

/**
 * Loads the libtorrent library of this computer. The native jar of libtorrent4j holds it as a
 * resource. The library must be a file before Java can load it, so this copies it out one time.
 */
object TorrentNative {
    @Volatile private var loaded = false

    /** The resource of the library for [os] and [arch], or null when libtorrent4j has none. */
    fun resource(os: String, arch: String): String? {
        val o = os.lowercase()
        val a = when (arch.lowercase()) {
            "amd64", "x86_64" -> "x86_64"
            "aarch64", "arm64" -> "arm64"
            else -> return null
        }
        return when {
            o.startsWith("mac") && a == "arm64" -> "lib/arm64/libtorrent4j.dylib"
            o.startsWith("windows") && a == "x86_64" -> "lib/x86_64/libtorrent4j.dll"
            o.startsWith("linux") && a == "x86_64" -> "lib/x86_64/libtorrent4j.so"
            else -> null
        }
    }

    /** Copies the library into [dir] and tells libtorrent4j where it is. */
    @Synchronized
    fun load(dir: File) {
        if (loaded) return
        val os = System.getProperty("os.name")
        val arch = System.getProperty("os.arch")
        val name = resource(os, arch) ?: throw IOException("Torrents do not play on $os $arch")
        val stream = TorrentNative::class.java.classLoader.getResourceAsStream(name)
            ?: throw IOException("The torrent library for $os $arch is not in the app")
        val file = File(dir, name.substringAfterLast('/'))
        dir.mkdirs()
        stream.use { input -> file.outputStream().use { input.copyTo(it) } }
        System.setProperty("libtorrent4j.jni.path", file.absolutePath)
        loaded = true
    }
}
