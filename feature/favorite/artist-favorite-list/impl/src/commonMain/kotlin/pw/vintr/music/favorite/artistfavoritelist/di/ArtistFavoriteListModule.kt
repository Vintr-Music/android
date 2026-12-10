package pw.vintr.music.favorite.artistfavoritelist.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import pw.vintr.music.favorite.artistfavoritelist.presentation.viewmodel.ArtistFavoriteListViewModel

val artistFavoriteListModule = module {
    viewModel { ArtistFavoriteListViewModel(get()) }
}
