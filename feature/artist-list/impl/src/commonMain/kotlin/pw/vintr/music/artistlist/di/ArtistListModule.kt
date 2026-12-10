package pw.vintr.music.artistlist.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import pw.vintr.music.artistlist.presentation.viewmodel.ArtistListViewModel

val artistListModule = module {
    viewModel { ArtistListViewModel(get()) }
}
