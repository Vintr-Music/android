package pw.vintr.music.app.di

import androidx.preference.PreferenceManager
import okhttp3.OkHttpClient
import org.koin.core.module.Module
import org.koin.dsl.module
import pw.vintr.music.core.data.di.coreDataPlatformModule
import pw.vintr.music.core.data.server.source.ServerPreferencesDataSource
import pw.vintr.music.core.data.user.source.UserPreferencesDataSource
import pw.vintr.music.core.network.NetworkConfig

actual val platformModules: List<Module> = listOf(
    module {
        includes(coreDataPlatformModule)

        single { PreferenceManager.getDefaultSharedPreferences(get()) }

        single {
            val userPreferencesDataSource: UserPreferencesDataSource = get()
            val serverPreferencesDataSource: ServerPreferencesDataSource = get()

            OkHttpClient.Builder()
                .addInterceptor { chain ->
                    val builder = chain.request().newBuilder()

                    userPreferencesDataSource.getAccessToken()?.let { accessToken ->
                        builder.addHeader(
                            "Authorization",
                            NetworkConfig.BEARER_PREFIX + accessToken,
                        )
                    }
                    serverPreferencesDataSource.getSelectedServerId()?.let { serverId ->
                        builder.addHeader(NetworkConfig.HEADER_MEDIA_SERVER_ID, serverId)
                    }

                    chain.proceed(builder.build())
                }
                .build()
        }
    },
)
