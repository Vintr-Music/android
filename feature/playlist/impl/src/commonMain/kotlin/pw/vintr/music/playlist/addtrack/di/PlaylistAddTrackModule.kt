package pw.vintr.music.playlist.addtrack.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import pw.vintr.music.playlist.addtrack.presentation.viewmodel.PlaylistAddTrackViewModel

internal val playlistAddTrackModule = module {
    viewModel { params ->
        PlaylistAddTrackViewModel(
            trackId = params.get(),
            playlistInteractor = get(),
            alertInteractor = get(),
        )
    }
}
