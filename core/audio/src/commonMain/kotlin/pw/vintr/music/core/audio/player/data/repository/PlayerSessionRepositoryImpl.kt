package pw.vintr.music.core.audio.player.data.repository

import kotlinx.coroutines.flow.Flow
import pw.vintr.music.core.audio.player.data.source.PlayerSessionCacheDataStore
import pw.vintr.music.core.audio.player.domain.repository.PlayerSessionRepository
import pw.vintr.music.core.database.cacheDomain.player.entity.PlayerSessionCacheObject

class PlayerSessionRepositoryImpl(
    private val playerSessionCacheDataStore: PlayerSessionCacheDataStore,
) : PlayerSessionRepository {

    override suspend fun savePlayerSession(session: PlayerSessionCacheObject) {
        playerSessionCacheDataStore.savePlayerSession(session)
    }

    override fun getPlayerSessionFlow(): Flow<PlayerSessionCacheObject?> =
        playerSessionCacheDataStore.getPlayerSessionFlow()

    override suspend fun getPlayerSession(): PlayerSessionCacheObject? =
        playerSessionCacheDataStore.getPlayerSession()

    override suspend fun removePlayerSession() {
        playerSessionCacheDataStore.removePlayerSession()
    }
}