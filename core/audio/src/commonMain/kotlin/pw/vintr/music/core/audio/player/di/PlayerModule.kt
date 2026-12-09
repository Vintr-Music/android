package pw.vintr.music.core.audio.player.di

import org.koin.dsl.module
import pw.vintr.music.core.audio.player.data.repository.PlayerConfigRepositoryImpl
import pw.vintr.music.core.audio.player.data.repository.PlayerSessionRepositoryImpl
import pw.vintr.music.core.audio.player.data.source.PlayerConfigPreferencesDataSource
import pw.vintr.music.core.audio.player.data.source.PlayerSessionCacheDataStore
import pw.vintr.music.core.audio.player.domain.interactor.PlayerInteractor
import pw.vintr.music.core.audio.player.domain.repository.PlayerConfigRepository
import pw.vintr.music.core.audio.player.domain.repository.PlayerSessionRepository
import pw.vintr.music.core.domain.di.interactor

val playerModule = module {
    single { PlayerSessionCacheDataStore(get(), get()) }
    single<PlayerSessionRepository> { PlayerSessionRepositoryImpl(get()) }
    single { PlayerConfigPreferencesDataSource(get()) }
    single<PlayerConfigRepository> { PlayerConfigRepositoryImpl(get()) }

    interactor {
        PlayerInteractor(
            mediaPlayerController = get(),
            audioRouteChecker = get(),
            playerSessionRepository = get(),
            playerConfigRepository = get(),
            settingsRepository = get(),
            mediaServerBaseUrlProvider = get(),
        )
    }
}