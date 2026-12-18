package pw.vintr.music.core.audio.player.domain.controller

import kotlinx.coroutines.flow.Flow
import pw.vintr.music.core.audio.player.domain.model.config.PlayerRepeatMode
import pw.vintr.music.core.audio.player.domain.model.config.PlayerShuffleMode

interface MediaPlayerController {

    val events: Flow<Unit>

    suspend fun connect()

    fun release()

    fun setMediaItems(items: List<PlaybackMediaItem>, startIndex: Int, startPositionMs: Long)

    fun addMediaItems(index: Int, items: List<PlaybackMediaItem>)

    fun addMediaItems(items: List<PlaybackMediaItem>)

    fun moveMediaItem(fromIndex: Int, toIndex: Int)

    fun clearMediaItems()

    fun play()

    fun pause()

    fun stop()

    fun seekTo(positionMs: Long)

    fun seekTo(mediaItemIndex: Int, positionMs: Long)

    fun seekToPrevious()

    fun seekToNext()

    var repeatMode: PlayerRepeatMode

    var shuffleMode: PlayerShuffleMode

    /**
     * Playback volume in range `0f..1f`.
     */
    var volume: Float

    val currentMediaItemId: String?

    val currentPosition: Long

    val duration: Long

    val isPlaying: Boolean

    val isLoading: Boolean

    val mediaItemCount: Int

    fun hasNoItems(): Boolean = mediaItemCount == 0
}