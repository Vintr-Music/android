package pw.vintr.music.app.di

import org.koin.dsl.module
import pw.vintr.music.core.domain.di.coreDomainModule
import pw.vintr.music.core.domain.di.interactor
import pw.vintr.music.core.domain.user.useCase.LogoutUseCase
import pw.vintr.music.core.data.server.source.ServerPreferencesDataSource
import pw.vintr.music.domain.favorite.FavoriteAlbumsInteractor
import pw.vintr.music.domain.favorite.FavoriteArtistsInteractor
import pw.vintr.music.domain.library.useCase.GetShuffledTracksPageUseCase
import pw.vintr.music.domain.mainPage.useCase.GetMainPageContentUseCase
import pw.vintr.music.domain.playlist.interactor.PlaylistInteractor
import pw.vintr.music.domain.playlist.useCase.ValidatePlaylistDescriptionUseCase
import pw.vintr.music.domain.playlist.useCase.ValidatePlaylistNameUseCase
import pw.vintr.music.domain.search.SearchHistoryInteractor
import pw.vintr.music.domain.server.useCase.accessControl.GetServerInviteListUseCase
import pw.vintr.music.domain.server.useCase.accessControl.GetServerInviteQRUseCase
import pw.vintr.music.domain.server.useCase.accessControl.GetServerMemberListUseCase
import pw.vintr.music.domain.server.useCase.connectNew.ConnectNewServerUseCase
import pw.vintr.music.domain.server.useCase.selection.GetIsServerSelectedUseCase
import pw.vintr.music.domain.server.useCase.selection.GetSelectedServerUseCase
import pw.vintr.music.domain.server.useCase.list.GetServerListUseCase
import pw.vintr.music.domain.server.useCase.selection.SelectServerUseCase
import pw.vintr.music.core.audio.di.coreAudioModule
import pw.vintr.music.core.audio.di.coreAudioAndroidModule

val domainModule = module {
    includes(coreAudioModule)
    includes(coreAudioAndroidModule)
    includes(coreDomainModule)

    single {
        LogoutUseCase(
            userRepository = get(),
            clearSelectedServerId = { get<ServerPreferencesDataSource>().removeSelectedServerId() },
        )
    }
    single { GetSelectedServerUseCase(get(), get()) }

    single { GetServerListUseCase(get(), get()) }
    single { SelectServerUseCase(get()) }
    single { GetIsServerSelectedUseCase(get()) }
    single { ConnectNewServerUseCase(get()) }
    single { GetServerInviteListUseCase(get()) }
    single { GetServerMemberListUseCase(get()) }
    single { GetServerInviteQRUseCase() }

    single { GetMainPageContentUseCase(get()) }
    single { GetShuffledTracksPageUseCase(get()) }
    single { ValidatePlaylistNameUseCase() }
    single { ValidatePlaylistDescriptionUseCase() }

    interactor { SearchHistoryInteractor(get()) }
    interactor { FavoriteAlbumsInteractor(get()) }
    interactor { FavoriteArtistsInteractor(get()) }
    interactor { PlaylistInteractor(get()) }
}
