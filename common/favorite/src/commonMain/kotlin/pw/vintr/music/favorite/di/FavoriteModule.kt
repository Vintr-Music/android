package pw.vintr.music.favorite.di

import org.koin.dsl.module
import pw.vintr.music.core.domain.di.interactor
import pw.vintr.music.favorite.data.repository.FavoriteRepository
import pw.vintr.music.favorite.data.source.FavoriteRemoteDataSource
import pw.vintr.music.favorite.domain.FavoriteAlbumsInteractor
import pw.vintr.music.favorite.domain.FavoriteArtistsInteractor

val favoriteModule = module {
    single { FavoriteRemoteDataSource(get()) }
    single { FavoriteRepository(get()) }
    interactor { FavoriteAlbumsInteractor(get()) }
    interactor { FavoriteArtistsInteractor(get()) }
}
