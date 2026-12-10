package pw.vintr.music.playlist.edit.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import pw.vintr.music.playlist.edit.presentation.viewmodel.PlaylistEditViewModel

internal val playlistEditModule = module {
    viewModel { params ->
        PlaylistEditViewModel(
            playlistId = params.get(),
            playlistInteractor = get(),
            validatePlaylistNameUseCase = get(),
            validatePlaylistDescriptionUseCase = get(),
        )
    }
}
