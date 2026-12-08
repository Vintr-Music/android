package pw.vintr.music.core.database.di

import androidx.room.Room
import androidx.room.RoomDatabase
import org.koin.core.module.Module
import org.koin.dsl.module
import pw.vintr.music.core.database.CACHE_DATABASE_NAME
import pw.vintr.music.core.database.CacheDatabase
import java.io.File

internal actual val platformDatabaseModule: Module = module {
    single<RoomDatabase.Builder<CacheDatabase>> {
        val dbFile = File(System.getProperty("user.home"), ".vintr-music/$CACHE_DATABASE_NAME")
        dbFile.parentFile?.mkdirs()
        Room.databaseBuilder<CacheDatabase>(
            name = dbFile.absolutePath,
        )
    }
}
