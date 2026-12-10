package pw.vintr.music.core.network.di

import org.koin.dsl.module
import org.koin.dsl.onClose
import pw.vintr.music.core.data.library.media.MediaServerBaseUrlProvider
import pw.vintr.music.core.data.library.media.MediaServerBaseUrlProviderImpl
import pw.vintr.music.core.network.NetworkConfig
import pw.vintr.music.core.network.client.HttpClientBuilder
import pw.vintr.music.core.network.engine.HttpClientEngineSetup
import pw.vintr.music.core.network.engine.NoOpHttpClientEngineSetup

val coreNetworkModule = module {
    single<MediaServerBaseUrlProvider> {
        MediaServerBaseUrlProviderImpl(NetworkConfig.BASE_URL)
    }
    single {
        HttpClientBuilder(
            userPreferencesDataSource = get(),
            serverPreferencesDataSource = get(),
            engineSetup = getOrNull<HttpClientEngineSetup>() ?: NoOpHttpClientEngineSetup,
        ).build()
    } onClose { client ->
        client?.close()
    }
}
