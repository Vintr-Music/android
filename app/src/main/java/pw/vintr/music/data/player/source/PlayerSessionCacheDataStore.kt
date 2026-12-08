package pw.vintr.music.data.player.source

import androidx.room.immediateTransaction
import androidx.room.useWriterConnection
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import pw.vintr.music.core.database.CacheDatabase
import pw.vintr.music.core.database.cacheDomain.player.PlayerSessionDao
import pw.vintr.music.core.database.cacheDomain.player.entity.PlayerSessionCacheObject

/**
 * Public API intentionally unchanged vs the Realm implementation:
 * - suspend savePlayerSession(PlayerSessionCacheObject)
 * - Flow&lt;PlayerSessionCacheObject?&gt; getPlayerSessionFlow()
 * - suspend getPlayerSession()
 * - suspend removePlayerSession()
 */
class PlayerSessionCacheDataStore(
    private val database: CacheDatabase,
    private val playerSessionDao: PlayerSessionDao,
) {

    suspend fun savePlayerSession(session: PlayerSessionCacheObject) {
        database.useWriterConnection { transactor ->
            transactor.immediateTransaction {
                val sessionRow = session.copy(id = PlayerSessionCacheObject.SINGLETON_ID)
                playerSessionDao.upsertSession(sessionRow)
                playerSessionDao.clearTracks()
                if (session.tracks.isNotEmpty()) {
                    playerSessionDao.insertTracks(
                        session.tracks.mapIndexed { index, track ->
                            track.copy(
                                rowId = 0,
                                sessionId = PlayerSessionCacheObject.SINGLETON_ID,
                                position = index,
                            )
                        }
                    )
                }
            }
        }
    }

    fun getPlayerSessionFlow(): Flow<PlayerSessionCacheObject?> =
        playerSessionDao.observe().map { it?.toCacheObject() }

    suspend fun getPlayerSession(): PlayerSessionCacheObject? =
        playerSessionDao.get()?.toCacheObject()

    suspend fun removePlayerSession() {
        database.useWriterConnection { transactor ->
            transactor.immediateTransaction {
                playerSessionDao.clearTracks()
                playerSessionDao.clearSession()
            }
        }
    }
}
