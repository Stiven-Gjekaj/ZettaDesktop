package io.github.stivengjekaj.zettastream.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.OkHttpClient
import okhttp3.Request
import org.junit.Test

class HeaderProxyTest {
    @Test
    fun onlyAHeaderThatVlcCannotSendNeedsTheProxy() {
        assertFalse(HeaderProxy.needed(mapOf("User-Agent" to "a", "referer" to "b")))
        assertTrue(HeaderProxy.needed(mapOf("Origin" to "https://a.example")))
    }

    @Test
    fun aLocalPathGivesBackTheRealLink() {
        val path = HeaderProxy.localPath("k1", "https://cdn.example/a/b.m3u8?t=1")
        assertEquals("/k1/https/cdn.example/a/b.m3u8?t=1", path)
        assertEquals("k1" to "https://cdn.example/a/b.m3u8?t=1", HeaderProxy.original(path))
    }

    @Test
    fun aPathOfAnotherFormIsNotALink() {
        assertNull(HeaderProxy.original("/favicon.ico"))
        assertNull(HeaderProxy.original("/k1/ftp/a.example/x"))
    }

    @Test
    fun theAbsoluteLinksOfAPlaylistGoThroughTheProxy() {
        val body = "#EXTM3U\n#EXT-X-KEY:METHOD=AES-128,URI=\"https://k.example/key\"\nhttps://cdn.example/seg1.ts\nseg2.ts"
        val out = HeaderProxy.rewritePlaylist(body, "k1").lines()
        assertEquals("#EXT-X-KEY:METHOD=AES-128,URI=\"/k1/https/k.example/key\"", out[1])
        assertEquals("/k1/https/cdn.example/seg1.ts", out[2])
        assertEquals("seg2.ts", out[3])
    }

    @Test
    fun aPlaylistIsKnownByItsTypeOrItsName() {
        assertTrue(HeaderProxy.isPlaylist("https://a.example/x", "application/vnd.apple.mpegurl"))
        assertTrue(HeaderProxy.isPlaylist("https://a.example/x.m3u8?t=1", ""))
        assertFalse(HeaderProxy.isPlaylist("https://a.example/x.mp4", "video/mp4"))
    }

    @Test
    fun theProxySendsTheHeadersAndChangesThePlaylist() {
        val origin = MockWebServer()
        origin.start()
        val base = origin.url("/").toString().removeSuffix("/")
        origin.enqueue(MockResponse.Builder().addHeader("Content-Type", "application/vnd.apple.mpegurl").body("#EXTM3U\n$base/seg1.ts\n").build())
        val http = OkHttpClient()
        val proxy = HeaderProxy(http)
        try {
            val local = proxy.url("$base/live.m3u8", mapOf("Origin" to "https://site.example"))
            val body = http.newCall(Request.Builder().url(local).build()).execute().use { it.body.string() }
            assertEquals("https://site.example", origin.takeRequest().headers["Origin"])
            val segment = body.lines()[1]
            assertTrue(segment, segment.startsWith("/") && segment.endsWith("/seg1.ts"))
        } finally {
            proxy.stop()
            origin.close()
        }
    }
}
