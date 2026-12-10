package pw.vintr.music.playlist.create.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import pw.vintr.music.playlist.create.presentation.viewmodel.PlaylistCreateViewModel

val playlistCreateModule = module {
    viewModel { PlaylistCreateViewModel(get(), get(), get()) }
}
