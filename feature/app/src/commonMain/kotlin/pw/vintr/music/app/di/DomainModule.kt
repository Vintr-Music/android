package pw.vintr.music.app.di

import org.koin.dsl.module
import pw.vintr.music.core.audio.di.coreAudioModule
import pw.vintr.music.core.audio.di.platformAudioModule
import pw.vintr.music.core.data.server.source.ServerPreferencesDataSource
import pw.vintr.music.core.domain.di.coreDomainModule
import pw.vintr.music.core.domain.user.useCase.LogoutUseCase

val domainModule = module {
    includes(coreAudioModule)
    includes(platformAudioModule)
    includes(coreDomainModule)

    single {
        LogoutUseCase(
            userRepository = get(),
            clearSelectedServerId = { get<ServerPreferencesDataSource>().removeSelectedServerId() },
        )
    }
}
