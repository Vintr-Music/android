package pw.vintr.music.core.audio.equalizer.domain.repository

import pw.vintr.music.core.database.cacheDomain.equalizer.entity.EqualizerCacheObject

interface EqualizerRepository {

    suspend fun saveEqualizer(equalizer: EqualizerCacheObject)

    suspend fun getEqualizer(): EqualizerCacheObject?
}