package pw.vintr.music.core.audio.player.domain.repository

interface PlayerConfigRepository {

    fun setRepeatMode(repeatMode: Int)

    fun getRepeatMode(): Int

    fun setShuffleMode(shuffleMode: Int)

    fun getShuffleMode(): Int
}