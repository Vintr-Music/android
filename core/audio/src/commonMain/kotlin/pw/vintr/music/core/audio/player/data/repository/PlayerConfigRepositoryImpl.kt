package pw.vintr.music.core.audio.player.data.repository

import pw.vintr.music.core.audio.player.data.source.PlayerConfigPreferencesDataSource
import pw.vintr.music.core.audio.player.domain.repository.PlayerConfigRepository

class PlayerConfigRepositoryImpl(
    private val preferencesDataSource: PlayerConfigPreferencesDataSource,
) : PlayerConfigRepository {

    override fun setRepeatMode(repeatMode: Int) {
        preferencesDataSource.setRepeatMode(repeatMode)
    }

    override fun getRepeatMode(): Int = preferencesDataSource.getRepeatMode()

    override fun setShuffleMode(shuffleMode: Int) {
        preferencesDataSource.setShuffleMode(shuffleMode)
    }

    override fun getShuffleMode(): Int = preferencesDataSource.getShuffleMode()
}