package pw.vintr.music.app.di

import androidx.preference.PreferenceManager
import okhttp3.OkHttpClient
import org.koin.dsl.module
import pw.vintr.music.core.data.di.coreDataModule
import pw.vintr.music.core.data.di.coreDataPlatformModule
import pw.vintr.music.core.data.user.source.UserPreferencesDataSource
import pw.vintr.music.core.data.server.source.ServerPreferencesDataSource
import pw.vintr.music.core.database.di.coreDatabaseModule
import pw.vintr.music.core.network.NetworkConfig
import pw.vintr.music.core.network.di.coreNetworkModule
import pw.vintr.music.data.playlist.repository.PlaylistRepository
import pw.vintr.music.data.playlist.source.PlaylistRemoteDataSource
import pw.vintr.music.data.server.repository.ServerRepository
import pw.vintr.music.data.server.source.ServerRemoteDataSource
import pw.vintr.music.favorite.di.favoriteModule

val dataModule = module {
    includes(coreDataModule)
    includes(coreDataPlatformModule)
    includes(coreNetworkModule)
    includes(coreDatabaseModule)
    includes(favoriteModule)

    // Preferences
    single { PreferenceManager.getDefaultSharedPreferences(get()) }

    // OkHttp for Media3 / Coil
    single {
        val userPreferencesDataSource: UserPreferencesDataSource = get()
        val serverPreferencesDataSource: ServerPreferencesDataSource = get()

        OkHttpClient.Builder()
            .addInterceptor { chain ->
                val builder = chain.request().newBuilder()

                userPreferencesDataSource.getAccessToken()?.let { accessToken ->
                    builder.addHeader(
                        "Authorization",
                        NetworkConfig.BEARER_PREFIX + accessToken
                    )
                }
                serverPreferencesDataSource.getSelectedServerId()?.let { serverId ->
                    builder.addHeader(NetworkConfig.HEADER_MEDIA_SERVER_ID, serverId)
                }

                chain.proceed(builder.build())
            }
            .build()
    }

    // Server
    single { ServerRemoteDataSource(get()) }
    single { ServerRepository(get(), get()) }

    // Playlist
    single { PlaylistRemoteDataSource(get()) }
    single { PlaylistRepository(get()) }
}
