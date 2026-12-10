package pw.vintr.music.artistdetails.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import pw.vintr.music.artistdetails.presentation.viewmodel.ArtistDetailsViewModel
import pw.vintr.music.artistdetails.presentation.viewmodel.ArtistTracksViewModel

val artistDetailsModule = module {
    viewModel { params ->
        ArtistDetailsViewModel(
            artist = params.get(),
            getArtistAlbumsUseCase = get(),
            getShuffledTracksPageUseCase = get(),
            favoriteArtistsInteractor = get(),
            playerInteractor = get(),
        )
    }
    viewModel { params ->
        ArtistTracksViewModel(
            artist = params.get(),
            playingSessionId = params.get(),
            getShuffledTracksPageUseCase = get(),
            playerInteractor = get(),
        )
    }
}
