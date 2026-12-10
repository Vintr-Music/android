package pw.vintr.music.albumdetails.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import pw.vintr.music.albumdetails.presentation.viewmodel.AlbumDetailsViewModel

val albumDetailsModule = module {
    viewModel { params ->
        AlbumDetailsViewModel(
            album = params.get(),
            playerInteractor = get(),
            getAlbumTracksUseCase = get(),
            favoriteAlbumsInteractor = get(),
        )
    }
}
