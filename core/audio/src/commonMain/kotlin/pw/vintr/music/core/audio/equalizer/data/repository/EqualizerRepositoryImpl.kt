package pw.vintr.music.core.audio.equalizer.data.repository

import pw.vintr.music.core.audio.equalizer.data.source.EqualizerCacheDataSource
import pw.vintr.music.core.audio.equalizer.data.source.EqualizerPreferencesDataSource
import pw.vintr.music.core.audio.equalizer.domain.repository.EqualizerRepository
import pw.vintr.music.core.database.cacheDomain.equalizer.entity.EqualizerCacheObject

class EqualizerRepositoryImpl(
    private val equalizerCacheDataStore: EqualizerCacheDataSource,
    private val equalizerPreferencesDataSource: EqualizerPreferencesDataSource,
) : EqualizerRepository {

    override suspend fun saveEqualizer(equalizer: EqualizerCacheObject) {
        equalizerCacheDataStore.saveEqualizer(equalizer)
        equalizerPreferencesDataSource.setEqualizer(equalizer)
    }

    override suspend fun getEqualizer(): EqualizerCacheObject? {
        return equalizerCacheDataStore.getEqualizer() ?: runCatching {
            equalizerPreferencesDataSource.getEqualizer()?.also { restoredData ->
                equalizerCacheDataStore.saveEqualizer(restoredData)
            }
        }.onFailure {
            it.printStackTrace()
            equalizerPreferencesDataSource.removeEqualizer()
        }.getOrNull()
    }
}