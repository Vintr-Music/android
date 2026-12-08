package pw.vintr.music.core.database

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.room.TypeConverters
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import pw.vintr.music.core.database.cacheDomain.equalizer.EqualizerDao
import pw.vintr.music.core.database.cacheDomain.equalizer.entity.BandCacheObject
import pw.vintr.music.core.database.cacheDomain.equalizer.entity.EqualizerCacheObject
import pw.vintr.music.core.database.cacheDomain.equalizer.entity.EqualizerPresetEntity
import pw.vintr.music.core.database.cacheDomain.player.PlayerSessionDao
import pw.vintr.music.core.database.cacheDomain.player.entity.PlayerSessionCacheObject
import pw.vintr.music.core.database.cacheDomain.player.entity.TrackCacheObject
import pw.vintr.music.core.database.cacheDomain.search.SearchHistoryDao
import pw.vintr.music.core.database.cacheDomain.search.entity.SearchHistoryCacheObject
import pw.vintr.music.core.database.converter.StringListConverter

/**
 * Local cache database (Room KMP).
 *
 * Replaces Realm for SearchHistory, PlayerSession and Equalizer.
 */
@Database(
    entities = [
        SearchHistoryCacheObject::class,
        PlayerSessionCacheObject::class,
        TrackCacheObject::class,
        EqualizerCacheObject::class,
        BandCacheObject::class,
        EqualizerPresetEntity::class,
    ],
    version = CACHE_DATABASE_VERSION,
    exportSchema = false,
)
@TypeConverters(StringListConverter::class)
@ConstructedBy(CacheDatabaseConstructor::class)
abstract class CacheDatabase : RoomDatabase() {

    abstract fun searchHistoryDao(): SearchHistoryDao

    abstract fun playerSessionDao(): PlayerSessionDao

    abstract fun equalizerDao(): EqualizerDao
}

@Suppress("NO_ACTUAL_FOR_EXPECT", "KotlinNoActualForExpect")
internal expect object CacheDatabaseConstructor : RoomDatabaseConstructor<CacheDatabase> {
    override fun initialize(): CacheDatabase
}

internal const val CACHE_DATABASE_NAME = "vintr_cache.db"
internal const val CACHE_DATABASE_VERSION = 1

internal fun createCacheDatabase(
    builder: RoomDatabase.Builder<CacheDatabase>,
): CacheDatabase = builder
    .fallbackToDestructiveMigration(dropAllTables = true)
    .setDriver(BundledSQLiteDriver())
    .setQueryCoroutineContext(Dispatchers.IO)
    .build()
