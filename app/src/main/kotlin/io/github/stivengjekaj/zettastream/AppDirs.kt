package io.github.stivengjekaj.zettastream

import java.io.File

/** The folders of the app: [files] keeps the data of the viewer, and [cache] can go at any time. */
data class AppDirs(val files: File, val cache: File) {
    companion object {
        /** The usual folders of each system, from the system name, the home folder, and the environment. */
        fun of(os: String, home: String, env: (String) -> String?): AppDirs {
            val o = os.lowercase()
            return when {
                o.startsWith("mac") -> AppDirs(
                    File(home, "Library/Application Support/ZettaStream"),
                    File(home, "Library/Caches/ZettaStream"),
                )
                o.startsWith("windows") -> {
                    val roaming = env("APPDATA") ?: "$home\\AppData\\Roaming"
                    val local = env("LOCALAPPDATA") ?: "$home\\AppData\\Local"
                    AppDirs(File(roaming, "ZettaStream"), File(local, "ZettaStream\\Cache"))
                }
                else -> AppDirs(
                    File(env("XDG_DATA_HOME")?.takeIf { it.isNotBlank() } ?: "$home/.local/share", "zettastream"),
                    File(env("XDG_CACHE_HOME")?.takeIf { it.isNotBlank() } ?: "$home/.cache", "zettastream"),
                )
            }
        }

        /** The folders of this computer. They exist after this call. */
        fun current(): AppDirs =
            of(System.getProperty("os.name"), System.getProperty("user.home"), System::getenv).also {
                it.files.mkdirs()
                it.cache.mkdirs()
            }
    }
}
