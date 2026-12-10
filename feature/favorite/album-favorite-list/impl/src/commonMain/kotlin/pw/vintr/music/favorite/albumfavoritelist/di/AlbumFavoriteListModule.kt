package pw.vintr.music.favorite.albumfavoritelist.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import pw.vintr.music.favorite.albumfavoritelist.presentation.viewmodel.AlbumFavoriteListViewModel

val albumFavoriteListModule = module {
    viewModel { AlbumFavoriteListViewModel(get()) }
}
