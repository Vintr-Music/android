package pw.vintr.music.playlist.create.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import pw.vintr.music.playlist.create.presentation.viewmodel.PlaylistCreateViewModel

internal val playlistCreateModule = module {
    viewModel { PlaylistCreateViewModel(get(), get(), get()) }
}
