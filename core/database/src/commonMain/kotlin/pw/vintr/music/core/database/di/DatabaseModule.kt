package pw.vintr.music.core.database.di

import org.koin.core.module.Module
import org.koin.dsl.module
import org.koin.dsl.onClose
import pw.vintr.music.core.database.CacheDatabase
import pw.vintr.music.core.database.createCacheDatabase

internal expect val platformDatabaseModule: Module

val coreDatabaseModule = module {
    includes(platformDatabaseModule)

    single {
        createCacheDatabase(builder = get())
    } onClose { database ->
        database?.close()
    }

    single { get<CacheDatabase>().searchHistoryDao() }
    single { get<CacheDatabase>().playerSessionDao() }
    single { get<CacheDatabase>().equalizerDao() }
}
