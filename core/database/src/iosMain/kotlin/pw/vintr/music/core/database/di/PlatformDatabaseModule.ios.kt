package pw.vintr.music.core.database.di

import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.cinterop.ExperimentalForeignApi
import org.koin.core.module.Module
import org.koin.dsl.module
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask
import pw.vintr.music.core.database.CACHE_DATABASE_NAME
import pw.vintr.music.core.database.CacheDatabase

internal actual val platformDatabaseModule: Module = module {
    single<RoomDatabase.Builder<CacheDatabase>> {
        Room.databaseBuilder<CacheDatabase>(
            name = documentDirectory() + "/$CACHE_DATABASE_NAME",
        )
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun documentDirectory(): String {
    val documentDirectory = NSFileManager.defaultManager.URLForDirectory(
        directory = NSDocumentDirectory,
        inDomain = NSUserDomainMask,
        appropriateForURL = null,
        create = false,
        error = null,
    )
    return requireNotNull(documentDirectory?.path)
}
