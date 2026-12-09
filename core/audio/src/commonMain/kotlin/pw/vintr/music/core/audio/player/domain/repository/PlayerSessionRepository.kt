package pw.vintr.music.core.audio.player.domain.repository

import kotlinx.coroutines.flow.Flow
import pw.vintr.music.core.database.cacheDomain.player.entity.PlayerSessionCacheObject

interface PlayerSessionRepository {

    suspend fun savePlayerSession(session: PlayerSessionCacheObject)

    fun getPlayerSessionFlow(): Flow<PlayerSessionCacheObject?>

    suspend fun getPlayerSession(): PlayerSessionCacheObject?

    suspend fun removePlayerSession()
}