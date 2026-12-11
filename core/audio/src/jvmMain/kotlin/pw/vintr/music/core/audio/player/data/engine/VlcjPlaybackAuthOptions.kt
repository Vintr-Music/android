package pw.vintr.music.core.audio.player.data.engine

import okhttp3.Request
import pw.vintr.music.core.data.server.source.ServerPreferencesDataSource
import pw.vintr.music.core.data.user.source.UserPreferencesDataSource
import pw.vintr.music.core.network.NetworkConfig
import java.net.HttpURLConnection
import java.net.URI

/**
 * Shared playback auth headers (same as OkHttp interceptor / ExoPlayer).
 *
 * Note: LibVLC does not reliably apply these via `:http-header=` — use
 * [AuthenticatedMediaProxy] for actual VLC playback.
 */
class VlcjPlaybackAuthOptions(
    private val userPreferencesDataSource: UserPreferencesDataSource,
    private val serverPreferencesDataSource: ServerPreferencesDataSource,
) {

    fun applyTo(connection: HttpURLConnection) {
        userPreferencesDataSource.getAccessToken()?.takeIf { it.isNotBlank() }?.let { token ->
            connection.setRequestProperty("Authorization", NetworkConfig.BEARER_PREFIX + token)
        }
        serverPreferencesDataSource.getSelectedServerId()?.takeIf { it.isNotBlank() }?.let { serverId ->
            connection.setRequestProperty(NetworkConfig.HEADER_MEDIA_SERVER_ID, serverId)
        }
    }

    fun applyTo(builder: Request.Builder) {
        userPreferencesDataSource.getAccessToken()?.takeIf { it.isNotBlank() }?.let { token ->
            builder.header("Authorization", NetworkConfig.BEARER_PREFIX + token)
        }
        serverPreferencesDataSource.getSelectedServerId()?.takeIf { it.isNotBlank() }?.let { serverId ->
            builder.header(NetworkConfig.HEADER_MEDIA_SERVER_ID, serverId)
        }
    }

    fun describeAuthPresence(): String {
        val hasToken = !userPreferencesDataSource.getAccessToken().isNullOrBlank()
        val hasServerId = !serverPreferencesDataSource.getSelectedServerId().isNullOrBlank()
        return "authHeader=$hasToken, serverHeader=$hasServerId"
    }

    /**
     * Probes the stream URL with the same headers the proxy uses.
     * Uses a 1-byte Range GET so we learn HTTP status without downloading the track.
     */
    fun diagnoseHttp(uri: String): String {
        var connection: HttpURLConnection? = null
        return try {
            connection = (URI(uri).toURL().openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = false
                connectTimeout = 8_000
                readTimeout = 8_000
                requestMethod = "GET"
                setRequestProperty("Range", "bytes=0-0")
                applyTo(this)
            }

            val code = connection.responseCode
            val message = connection.responseMessage
            val contentType = connection.contentType
            val contentRange = connection.getHeaderField("Content-Range")
            val bodyHint = runCatching {
                val stream = if (code in 200..299 || code == 206) {
                    connection.inputStream
                } else {
                    connection.errorStream
                }
                stream?.bufferedReader()?.use { reader ->
                    reader.readText().take(180).replace('\n', ' ').replace('\r', ' ')
                }
            }.getOrNull()

            buildString {
                append("HTTP $code $message")
                contentType?.let { append("; contentType=$it") }
                contentRange?.let { append("; contentRange=$it") }
                if (!bodyHint.isNullOrBlank()) {
                    append("; body=$bodyHint")
                }
            }
        } catch (throwable: Throwable) {
            "HTTP probe failed: ${throwable.javaClass.simpleName}: ${throwable.message}"
        } finally {
            connection?.disconnect()
        }
    }
}
