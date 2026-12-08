package pw.vintr.music.core.network.di

import org.koin.dsl.module
import org.koin.dsl.onClose
import pw.vintr.music.core.network.client.HttpClientBuilder

val coreNetworkModule = module {
    single {
        HttpClientBuilder(
            userPreferencesDataSource = get(),
            serverPreferencesDataSource = get(),
        ).build()
    } onClose { client ->
        client?.close()
    }
}
