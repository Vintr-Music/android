package pw.vintr.music.core.domain.di

import org.koin.dsl.bind
import org.koin.dsl.module
import pw.vintr.music.core.domain.primaryLoader.PrimaryLoaderInteractor
import pw.vintr.music.core.domain.primaryLoader.PrimaryLoaderInteractorImpl
import pw.vintr.music.core.domain.user.useCase.AuthorizeUseCase
import pw.vintr.music.core.domain.user.useCase.GetAuthorizeStateUseCase
import pw.vintr.music.core.domain.user.useCase.GetProfileUseCase
import pw.vintr.music.core.domain.user.useCase.RegisterUseCase
import pw.vintr.music.core.domain.library.useCase.GetAlbumTracksUseCase
import pw.vintr.music.core.domain.library.useCase.GetArtistAlbumsUseCase
import pw.vintr.music.core.domain.library.useCase.GetArtistListUseCase
import pw.vintr.music.core.domain.library.useCase.GetShuffledTracksPageUseCase
import pw.vintr.music.core.domain.library.useCase.SearchLibraryUseCase
import pw.vintr.music.core.domain.library.useCase.SearchTracksUseCase
import pw.vintr.music.core.domain.alert.interactor.AlertInteractor
import pw.vintr.music.core.domain.settings.PlaybackSettingsInteractor

val coreDomainModule = module {
    interactor { PrimaryLoaderInteractorImpl() } bind PrimaryLoaderInteractor::class
    interactor { AlertInteractor() }

    single { AuthorizeUseCase(get()) }
    single { RegisterUseCase(get()) }
    single { GetAuthorizeStateUseCase(get()) }
    single { GetProfileUseCase(get()) }

    single { GetAlbumTracksUseCase(get()) }
    single { GetArtistListUseCase(get()) }
    single { GetArtistAlbumsUseCase(get()) }
    single { GetShuffledTracksPageUseCase(get()) }
    single { SearchLibraryUseCase(get()) }
    single { SearchTracksUseCase(get()) }

    interactor { PlaybackSettingsInteractor(get()) }
}
