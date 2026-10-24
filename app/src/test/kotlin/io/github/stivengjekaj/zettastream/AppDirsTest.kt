package io.github.stivengjekaj.zettastream

import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

class AppDirsTest {
    @Test
    fun macUsesTheLibraryFolders() {
        val dirs = AppDirs.of("Mac OS X", "/Users/a") { null }
        assertEquals(File("/Users/a/Library/Application Support/ZettaStream"), dirs.files)
        assertEquals(File("/Users/a/Library/Caches/ZettaStream"), dirs.cache)
    }

    @Test
    fun windowsUsesTheAppDataFolders() {
        val env = mapOf("APPDATA" to "R", "LOCALAPPDATA" to "L")
        val dirs = AppDirs.of("Windows 11", "H") { env[it] }
        assertEquals(File("R", "ZettaStream"), dirs.files)
        assertEquals(File("L", "ZettaStream\\Cache"), dirs.cache)
    }

    @Test
    fun linuxFollowsTheXdgFolders() {
        val env = mapOf("XDG_DATA_HOME" to "/d", "XDG_CACHE_HOME" to "")
        val dirs = AppDirs.of("Linux", "/home/a") { env[it] }
        assertEquals(File("/d/zettastream"), dirs.files)
        assertEquals(File("/home/a/.cache/zettastream"), dirs.cache)
    }
}
