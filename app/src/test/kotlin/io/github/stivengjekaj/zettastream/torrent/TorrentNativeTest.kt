package io.github.stivengjekaj.zettastream.torrent

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TorrentNativeTest {
    @Test
    fun eachDesktopWithABuildGetsItsLibrary() {
        assertEquals("lib/arm64/libtorrent4j.dylib", TorrentNative.resource("Mac OS X", "aarch64"))
        assertEquals("lib/x86_64/libtorrent4j.dll", TorrentNative.resource("Windows 11", "amd64"))
        assertEquals("lib/x86_64/libtorrent4j.so", TorrentNative.resource("Linux", "amd64"))
    }

    @Test
    fun aDesktopWithNoBuildGetsNone() {
        assertNull(TorrentNative.resource("Mac OS X", "x86_64"))
        assertNull(TorrentNative.resource("Linux", "aarch64"))
        assertNull(TorrentNative.resource("Windows 11", "x86"))
    }
}
