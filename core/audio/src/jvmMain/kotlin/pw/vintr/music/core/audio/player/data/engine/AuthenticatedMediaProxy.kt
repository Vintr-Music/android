package pw.vintr.music.core.audio.player.data.engine

import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.URI
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference
import java.util.logging.Level
import java.util.logging.Logger

/**
 * Localhost reverse-proxy that injects playback auth headers for LibVLC.
 *
 * LibVLC cannot send `Authorization: Bearer` via `:http-header=` reliably, so it
 * plays `http://127.0.0.1:<port>/stream/<id>.<ext>` while this proxy fetches the
 * real URL (with the same headers as OkHttp / ExoPlayer) and **forwards Range**.
 *
 * Path extension + Content-Type matter for m4a/mp4: without them LibVLC often
 * fails demux and fires `finished` immediately. Only requested byte ranges are
 * pulled from upstream — no full-file download.
 */
class AuthenticatedMediaProxy(
    private val playbackAuthOptions: VlcjPlaybackAuthOptions,
) {

    private val logger = Logger.getLogger(AuthenticatedMediaProxy::class.java.name)
    private val serverRef = AtomicReference<HttpServer?>(null)
    private val routes = ConcurrentHashMap<String, Route>()

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .retryOnConnectionFailure(true)
        .build()

    @Synchronized
    fun ensureStarted() {
        if (serverRef.get() != null) return

        val server = HttpServer.create(
            InetSocketAddress(InetAddress.getByName("127.0.0.1"), 0),
            /* backlog */ 0,
        )
        server.createContext(STREAM_PATH, ::handle)
        server.executor = Executors.newCachedThreadPool { runnable ->
            Thread(runnable, "vintr-media-proxy").apply { isDaemon = true }
        }
        server.start()
        serverRef.set(server)
        logger.log(Level.INFO, "Authenticated media proxy listening on ${baseUrl()}")
    }

    @Synchronized
    fun stop() {
        serverRef.getAndSet(null)?.stop(0)
        routes.clear()
        httpClient.connectionPool.evictAll()
    }

    fun proxyUrl(mediaId: String, remoteUri: String): String {
        ensureStarted()
        val routeId = sanitizeRouteId(mediaId)
        val extension = extensionOf(remoteUri)
        routes[routeId] = Route(
            remoteUri = remoteUri,
            contentType = contentTypeFor(remoteUri),
            extension = extension,
        )
        // Extension in the path helps LibVLC pick mp4/aac demuxers for m4a.
        return "${baseUrl()}$STREAM_PATH/$routeId$extension"
    }

    fun demuxOptionsFor(remoteUri: String): Array<String> {
        val lower = remoteUri.lowercase()
        return when {
            lower.contains(".m4a") ||
                lower.contains(".m4b") ||
                lower.contains(".mp4") ||
                lower.contains(".mov") -> arrayOf(":demux=mp4")
            else -> emptyArray()
        }
    }

    private fun baseUrl(): String {
        val port = serverRef.get()?.address?.port
            ?: error("Authenticated media proxy is not started")
        return "http://127.0.0.1:$port"
    }

    private fun handle(exchange: HttpExchange) {
        var upstream: Response? = null
        var headersSent = false
        try {
            val method = exchange.requestMethod.uppercase()
            if (method != "GET" && method != "HEAD") {
                exchange.sendResponseHeaders(405, -1)
                headersSent = true
                return
            }

            val routeId = parseRouteId(exchange.requestURI.path)
            val route = routeId?.let { routes[it] }
            if (routeId.isNullOrBlank() || route == null || !isAllowedTarget(route.remoteUri)) {
                logger.log(Level.WARNING, "Rejected proxy route path=${exchange.requestURI.path}")
                exchange.sendResponseHeaders(404, -1)
                headersSent = true
                return
            }

            val rangeHeader = exchange.requestHeaders.getFirst("Range")
            logger.log(
                Level.INFO,
                "Proxy $method id=$routeId range=${rangeHeader ?: "<none>"} type=${route.contentType}",
            )

            val requestBuilder = Request.Builder()
                .url(route.remoteUri)
                .method(method, null)
                .header("Accept-Encoding", "identity")
                .header("Connection", "close")

            playbackAuthOptions.applyTo(requestBuilder)
            if (!rangeHeader.isNullOrBlank()) {
                requestBuilder.header("Range", rangeHeader)
            }

            upstream = httpClient.newCall(requestBuilder.build()).execute()
            val body = upstream.body
            val status = upstream.code
            val upstreamType = upstream.header("Content-Type")
            val contentRange = upstream.header("Content-Range")
            val acceptRanges = upstream.header("Accept-Ranges")
            val contentLength = body?.contentLength()
                ?: upstream.header("Content-Length")?.toLongOrNull()
                ?: -1L

            val responseHeaders = exchange.responseHeaders
            responseHeaders.set("Content-Type", route.contentType.ifBlank { upstreamType ?: "application/octet-stream" })
            contentRange?.let { responseHeaders.set("Content-Range", it) }
            responseHeaders.set("Accept-Ranges", acceptRanges ?: "bytes")

            if (method == "HEAD" || body == null) {
                if (contentLength >= 0L) {
                    responseHeaders.set("Content-Length", contentLength.toString())
                }
                exchange.sendResponseHeaders(status, -1)
                headersSent = true
                body?.close()
                return
            }

            // Fixed length preserves Content-Length / enables VLC Range seeking for m4a.
            val responseLength = if (contentLength >= 0L) contentLength else 0L
            exchange.sendResponseHeaders(status, responseLength)
            headersSent = true

            body.byteStream().use { input ->
                val output = exchange.responseBody
                try {
                    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                    while (true) {
                        val read = input.read(buffer)
                        if (read < 0) break
                        output.write(buffer, 0, read)
                    }
                    output.flush()
                } catch (ioException: IOException) {
                    if (!isClientAbort(ioException)) throw ioException
                } finally {
                    try {
                        output.close()
                    } catch (ioException: IOException) {
                        if (!isClientAbort(ioException)) throw ioException
                    }
                }
            }
        } catch (throwable: Throwable) {
            if (isClientAbort(throwable)) {
                logger.log(Level.FINE, "Client aborted proxy stream (normal for m4a/mp4 seek)")
            } else {
                logger.log(Level.WARNING, "Authenticated media proxy request failed", throwable)
                if (!headersSent) {
                    runCatching { exchange.sendResponseHeaders(502, -1) }
                }
            }
        } finally {
            runCatching { exchange.close() }
            runCatching { upstream?.close() }
        }
    }

    private fun parseRouteId(path: String): String? {
        val name = path.removePrefix(STREAM_PATH).trim('/')
        if (name.isBlank()) return null
        // /stream/<id>.m4a → <id>
        val dot = name.lastIndexOf('.')
        return if (dot > 0) name.substring(0, dot) else name
    }

    private fun sanitizeRouteId(mediaId: String): String =
        mediaId.replace(Regex("[^A-Za-z0-9._-]"), "_")

    private fun extensionOf(remoteUri: String): String {
        val match = EXTENSION_REGEX.findAll(remoteUri).lastOrNull()
        return match?.value?.lowercase() ?: ".bin"
    }

    private fun contentTypeFor(remoteUri: String): String {
        val lower = remoteUri.lowercase()
        return when {
            lower.contains(".m4a") || lower.contains(".m4b") || lower.contains(".mp4") || lower.contains(".mov") ->
                "audio/mp4"
            lower.contains(".aac") -> "audio/aac"
            lower.contains(".mp3") -> "audio/mpeg"
            lower.contains(".flac") -> "audio/flac"
            lower.contains(".ogg") || lower.contains(".opus") -> "audio/ogg"
            lower.contains(".wav") -> "audio/wav"
            else -> "application/octet-stream"
        }
    }

    private fun isAllowedTarget(target: String): Boolean {
        return try {
            val uri = URI(target)
            val scheme = uri.scheme?.lowercase()
            scheme == "http" || scheme == "https"
        } catch (_: Throwable) {
            false
        }
    }

    private fun isClientAbort(throwable: Throwable): Boolean {
        var current: Throwable? = throwable
        while (current != null) {
            val message = current.message?.lowercase().orEmpty()
            if (
                message.contains("connection reset") ||
                message.contains("broken pipe") ||
                message.contains("insufficient bytes") ||
                message.contains("forcibly closed") ||
                message.contains("aborted") ||
                message.contains("stream is closed")
            ) {
                return true
            }
            current = current.cause
        }
        return false
    }

    private data class Route(
        val remoteUri: String,
        val contentType: String,
        val extension: String,
    )

    companion object {
        private const val STREAM_PATH = "/stream"
        private const val DEFAULT_BUFFER_SIZE = 16 * 1024
        private val EXTENSION_REGEX =
            Regex("""\.(m4a|mp4|m4b|aac|mp3|flac|ogg|opus|wav|mov)""", RegexOption.IGNORE_CASE)
    }
}
