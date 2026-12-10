package pw.vintr.music.playlist.details.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import pw.vintr.music.playlist.details.presentation.viewmodel.PlaylistDetailsViewModel

internal val playlistDetailsModule = module {
    viewModel { params ->
        PlaylistDetailsViewModel(
            playlistId = params.get(),
            playerInteractor = get(),
            playlistInteractor = get(),
        )
    }
}
