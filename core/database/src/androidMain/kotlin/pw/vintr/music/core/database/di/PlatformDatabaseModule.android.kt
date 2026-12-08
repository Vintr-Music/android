package pw.vintr.music.core.database.di

import androidx.room.Room
import androidx.room.RoomDatabase
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module
import pw.vintr.music.core.database.CACHE_DATABASE_NAME
import pw.vintr.music.core.database.CacheDatabase

internal actual val platformDatabaseModule: Module = module {
    single<RoomDatabase.Builder<CacheDatabase>> {
        val context = androidContext().applicationContext
        Room.databaseBuilder<CacheDatabase>(
            context = context,
            name = context.getDatabasePath(CACHE_DATABASE_NAME).absolutePath,
        )
    }
}
