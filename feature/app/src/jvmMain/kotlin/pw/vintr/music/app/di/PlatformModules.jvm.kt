package pw.vintr.music.app.di

import io.ktor.client.engine.okhttp.OkHttpConfig
import okhttp3.Dispatcher
import okhttp3.OkHttpClient
import okhttp3.Protocol
import org.koin.core.module.Module
import org.koin.dsl.module
import pw.vintr.music.core.data.preferences.FileKeyValuePreferences
import pw.vintr.music.core.data.preferences.KeyValuePreferences
import pw.vintr.music.core.data.server.source.ServerPreferencesDataSource
import pw.vintr.music.core.data.user.source.UserPreferencesDataSource
import pw.vintr.music.core.network.NetworkConfig
import pw.vintr.music.core.network.engine.HttpClientEngineSetup
import java.util.concurrent.TimeUnit

actual val platformModules: List<Module> = listOf(
    module {
        single<KeyValuePreferences> { FileKeyValuePreferences() }

        single {
            val userPreferencesDataSource: UserPreferencesDataSource = get()
            val serverPreferencesDataSource: ServerPreferencesDataSource = get()

            OkHttpClient.Builder()
                .protocols(listOf(Protocol.HTTP_1_1))
                .dispatcher(
                    Dispatcher().apply {
                        maxRequests = 64
                        maxRequestsPerHost = 32
                    },
                )
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .retryOnConnectionFailure(true)
                .addInterceptor { chain ->
                    val builder = chain.request().newBuilder()

                    userPreferencesDataSource.getAccessToken()?.let { accessToken ->
                        builder.header(
                            "Authorization",
                            NetworkConfig.BEARER_PREFIX + accessToken,
                        )
                    }
                    serverPreferencesDataSource.getSelectedServerId()?.let { serverId ->
                        builder.header(NetworkConfig.HEADER_MEDIA_SERVER_ID, serverId)
                    }

                    chain.proceed(builder.build())
                }
                .build()
        }

        single<HttpClientEngineSetup> {
            val okHttpClient = get<OkHttpClient>()
            HttpClientEngineSetup { config ->
                config.engine {
                    (this as OkHttpConfig).preconfigured = okHttpClient
                }
            }
        }
    },
)
