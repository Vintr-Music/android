package pw.vintr.music.core.network.client

import io.ktor.client.HttpClient
import io.ktor.client.plugins.DefaultRequest
import io.ktor.client.plugins.HttpRequestRetry
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.plugins.observer.ResponseObserver
import io.ktor.client.request.header
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import pw.vintr.music.core.data.server.source.ServerPreferencesDataSource
import pw.vintr.music.core.data.user.source.UserPreferencesDataSource
import pw.vintr.music.core.network.NetworkConfig
import pw.vintr.music.core.network.engine.HttpClientEngineSetup
import pw.vintr.music.core.network.engine.NoOpHttpClientEngineSetup
import pw.vintr.music.core.network.engine.platformHttpClientEngineFactory

class HttpClientBuilder(
    private val userPreferencesDataSource: UserPreferencesDataSource,
    private val serverPreferencesDataSource: ServerPreferencesDataSource,
    private val engineSetup: HttpClientEngineSetup = NoOpHttpClientEngineSetup,
) {

    fun build(): HttpClient = HttpClient(platformHttpClientEngineFactory()) {
        engineSetup.apply(this)

        expectSuccess = true

        installContentNegotiation()

        install(HttpRequestRetry) {
            retryOnServerErrors(maxRetries = 2)
            retryOnException(maxRetries = 2, retryOnTimeout = true)
            exponentialDelay()
        }

        install(Logging) {
            logger = object : Logger {
                override fun log(message: String) {
                    println("Logger Ktor => $message")
                }
            }
            level = LogLevel.ALL
        }

        install(ResponseObserver) {
            onResponse { response ->
                println("HTTP status: ${response.status.value}")
            }
        }

        install(DefaultRequest) {
            url(NetworkConfig.BASE_URL)
            header(HttpHeaders.ContentType, ContentType.Application.Json)

            userPreferencesDataSource.getAccessToken()?.let { accessToken ->
                println("HTTP auth token: $accessToken")
                header(
                    HttpHeaders.Authorization,
                    NetworkConfig.BEARER_PREFIX + accessToken,
                )
            }

            if (!headers.contains(NetworkConfig.HEADER_MEDIA_SERVER_ID)) {
                serverPreferencesDataSource.getSelectedServerId()?.let { serverId ->
                    header(NetworkConfig.HEADER_MEDIA_SERVER_ID, serverId)
                }
            }
        }
    }
}
