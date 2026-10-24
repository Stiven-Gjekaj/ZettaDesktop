package io.github.stivengjekaj.zettastream.player

import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import io.github.stivengjekaj.zettastream.diag.Diagnostics
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.InetAddress
import java.net.InetSocketAddress
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors

/**
 * Sends the headers of a stream that VLC cannot send, such as Origin or Cookie. VLC asks
 * this server on 127.0.0.1, and the server asks the real server with the headers.
 * A link has the form `/<key>/<scheme>/<host and path>`, so that a relative link in an
 * HLS playlist stays under the same key. An absolute link in a playlist changes to this form.
 */
class HeaderProxy(private val http: OkHttpClient) {
    private val headers = ConcurrentHashMap<String, Map<String, String>>()
    private var server: HttpServer? = null

    /** The local link for [url] with [requestHeaders]. */
    @Synchronized
    fun url(url: String, requestHeaders: Map<String, String>): String {
        val key = UUID.randomUUID().toString().take(8)
        headers[key] = requestHeaders
        val port = (server ?: start()).address.port
        return "http://127.0.0.1:$port" + localPath(key, url)
    }

    /** Forgets the headers of each stream. */
    fun clear() = headers.clear()

    private fun start(): HttpServer = HttpServer.create(InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0).also {
        it.createContext("/") { exchange -> runCatching { serve(exchange) }.onFailure { e -> Diagnostics.log("Proxy", "request failed", e); exchange.close() } }
        it.executor = Executors.newCachedThreadPool { r -> Thread(r, "header-proxy").apply { isDaemon = true } }
        it.start()
        server = it
    }

    private fun serve(exchange: HttpExchange) {
        val (key, url) = original(exchange.requestURI.rawPath + (exchange.requestURI.rawQuery?.let { "?$it" } ?: ""))
            ?: return exchange.sendResponseHeaders(404, -1).also { exchange.close() }
        val extra = headers[key] ?: return exchange.sendResponseHeaders(404, -1).also { exchange.close() }
        val request = Request.Builder().url(url).apply {
            extra.forEach { (k, v) -> header(k, v) }
            exchange.requestHeaders.getFirst("Range")?.let { header("Range", it) }
        }.build()
        http.newCall(request).execute().use { response ->
            listOf("Content-Type", "Content-Range", "Accept-Ranges").forEach { name ->
                response.header(name)?.let { exchange.responseHeaders.add(name, it) }
            }
            val type = response.header("Content-Type").orEmpty().lowercase()
            if (isPlaylist(url, type)) {
                val body = rewritePlaylist(response.body.string(), key).toByteArray()
                exchange.sendResponseHeaders(response.code, body.size.toLong())
                exchange.responseBody.use { it.write(body) }
            } else {
                val length = response.body.contentLength()
                exchange.sendResponseHeaders(response.code, if (length >= 0) length else 0)
                exchange.responseBody.use { out -> response.body.byteStream().copyTo(out) }
            }
        }
    }

    fun stop() {
        server?.stop(0)
        server = null
    }

    companion object {
        /** True when VLC needs the proxy: the stream has a header that VLC cannot send. */
        fun needed(headers: Map<String, String>): Boolean =
            headers.keys.any { !it.equals("User-Agent", ignoreCase = true) && !it.equals("Referer", ignoreCase = true) }

        /** The local path of [url] under [key]. */
        fun localPath(key: String, url: String): String {
            val scheme = url.substringBefore("://")
            return "/$key/$scheme/${url.substringAfter("://")}"
        }

        /** The key and the real link of a local path. Null for a path that is not one. */
        fun original(path: String): Pair<String, String>? {
            val parts = path.removePrefix("/").split('/', limit = 3)
            if (parts.size < 3 || parts[1] !in setOf("http", "https")) return null
            return parts[0] to "${parts[1]}://${parts[2]}"
        }

        fun isPlaylist(url: String, type: String): Boolean =
            "mpegurl" in type || url.substringBefore('?').lowercase().endsWith(".m3u8")

        /** Changes each absolute link of an HLS playlist, in a line or in a URI attribute, to the local form. */
        fun rewritePlaylist(body: String, key: String): String = body.lines().joinToString("\n") { line ->
            when {
                line.startsWith("http://") || line.startsWith("https://") -> localPath(key, line.trim())
                line.startsWith("#") && "URI=\"http" in line ->
                    Regex("""URI="(https?://[^"]+)"""").replace(line) { "URI=\"${localPath(key, it.groupValues[1])}\"" }
                else -> line
            }
        }
    }
}
