package pw.vintr.music.core.audio.player.data.controller

import android.content.ComponentName
import android.content.Context
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import pw.vintr.music.core.audio.player.data.mapper.toMediaItems
import pw.vintr.music.core.audio.player.domain.controller.MediaPlayerController
import pw.vintr.music.core.audio.player.domain.controller.PlaybackMediaItem
import pw.vintr.music.core.audio.player.domain.model.config.PlayerRepeatMode
import pw.vintr.music.core.audio.player.domain.model.config.PlayerShuffleMode
import pw.vintr.music.core.audio.player.service.VintrMusicService
import kotlin.coroutines.resume

class Media3MediaPlayerController(
    private val applicationContext: Context,
) : MediaPlayerController {

    private val sessionToken = SessionToken(
        applicationContext,
        ComponentName(applicationContext, VintrMusicService::class.java),
    )

    private val controllerFuture: ListenableFuture<MediaController> = MediaController
        .Builder(applicationContext, sessionToken)
        .buildAsync()

    private var controller: MediaController? = null

    private val eventSink = MutableSharedFlow<Unit>(extraBufferCapacity = 64)

    override val events: Flow<Unit> = eventSink.asSharedFlow()

    private val playerListener = @UnstableApi object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) {
            eventSink.tryEmit(Unit)
        }
    }

    override suspend fun connect() {
        suspendCancellableCoroutine { continuation ->
            controllerFuture.addListener({
                controller = controllerFuture.get()
                controller?.addListener(playerListener)
                continuation.resume(Unit)
            }, MoreExecutors.directExecutor())
        }
    }

    override fun release() {
        controller?.removeListener(playerListener)
        MediaController.releaseFuture(controllerFuture)
    }

    override fun setMediaItems(items: List<PlaybackMediaItem>, startIndex: Int, startPositionMs: Long) {
        controller?.setMediaItems(items.toMediaItems(), startIndex, startPositionMs)
    }

    override fun addMediaItems(index: Int, items: List<PlaybackMediaItem>) {
        controller?.addMediaItems(index, items.toMediaItems())
    }

    override fun addMediaItems(items: List<PlaybackMediaItem>) {
        controller?.addMediaItems(items.toMediaItems())
    }

    override fun moveMediaItem(fromIndex: Int, toIndex: Int) {
        controller?.moveMediaItem(fromIndex, toIndex)
    }

    override fun clearMediaItems() {
        controller?.clearMediaItems()
    }

    override fun play() {
        controller?.play()
    }

    override fun pause() {
        controller?.pause()
    }

    override fun stop() {
        controller?.stop()
    }

    override fun seekTo(positionMs: Long) {
        controller?.seekTo(positionMs)
    }

    override fun seekTo(mediaItemIndex: Int, positionMs: Long) {
        controller?.seekTo(mediaItemIndex, positionMs)
    }

    override fun seekToPrevious() {
        controller?.seekToPrevious()
    }

    override fun seekToNext() {
        controller?.seekToNextMediaItem()
    }

    override var repeatMode: PlayerRepeatMode
        get() = controller?.repeatMode.toDomainRepeatMode()
        set(value) {
            controller?.repeatMode = value.toMedia3RepeatMode()
        }

    override var shuffleMode: PlayerShuffleMode
        get() = if (controller?.shuffleModeEnabled == true) PlayerShuffleMode.ON else PlayerShuffleMode.OFF
        set(value) {
            controller?.shuffleModeEnabled = value == PlayerShuffleMode.ON
        }

    override var volume: Float
        get() = controller?.volume ?: 1f
        set(value) {
            controller?.volume = value.coerceIn(0f, 1f)
        }

    override val currentMediaItemId: String?
        get() = controller?.currentMediaItem?.mediaId

    override val currentPosition: Long
        get() = controller?.currentPosition ?: 0L

    override val duration: Long
        get() = controller?.duration ?: 0L

    override val isPlaying: Boolean
        get() = controller?.isPlaying == true

    override val isLoading: Boolean
        get() = controller?.isLoading == true

    override val mediaItemCount: Int
        get() = controller?.mediaItemCount ?: 0

    private fun Int?.toDomainRepeatMode(): PlayerRepeatMode = when (this) {
        Player.REPEAT_MODE_ONE -> PlayerRepeatMode.ON_SINGLE
        Player.REPEAT_MODE_ALL -> PlayerRepeatMode.ON_SESSION
        else -> PlayerRepeatMode.OFF
    }

    private fun PlayerRepeatMode.toMedia3RepeatMode(): Int = when (this) {
        PlayerRepeatMode.OFF -> Player.REPEAT_MODE_OFF
        PlayerRepeatMode.ON_SINGLE -> Player.REPEAT_MODE_ONE
        PlayerRepeatMode.ON_SESSION -> Player.REPEAT_MODE_ALL
    }
}