package pw.vintr.music.data.player.repository

import pw.vintr.music.core.database.cacheDomain.player.entity.PlayerSessionCacheObject
import pw.vintr.music.data.player.source.PlayerSessionCacheDataStore

class PlayerSessionRepository(
    private val playerSessionCacheDataStore: PlayerSessionCacheDataStore,
) {

    suspend fun savePlayerSession(
        session: PlayerSessionCacheObject
    ) = playerSessionCacheDataStore.savePlayerSession(session)

    fun getPlayerSessionFlow() = playerSessionCacheDataStore
        .getPlayerSessionFlow()

    suspend fun getPlayerSession(): PlayerSessionCacheObject? = playerSessionCacheDataStore
        .getPlayerSession()

    suspend fun removePlayerSession() = playerSessionCacheDataStore
        .removePlayerSession()
}
