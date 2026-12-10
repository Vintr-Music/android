package pw.vintr.music.playlist.list.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import pw.vintr.music.playlist.list.presentation.viewmodel.PlaylistListViewModel

val playlistListModule = module {
    viewModel { PlaylistListViewModel(get()) }
}
