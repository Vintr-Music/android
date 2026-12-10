package pw.vintr.music.app.di

import org.koin.dsl.module
import pw.vintr.music.core.data.di.coreDataModule
import pw.vintr.music.core.database.di.coreDatabaseModule
import pw.vintr.music.core.network.di.coreNetworkModule
import pw.vintr.music.favorite.di.favoriteModule

val dataModule = module {
    includes(coreDataModule)
    includes(coreNetworkModule)
    includes(coreDatabaseModule)
    includes(favoriteModule)
}
