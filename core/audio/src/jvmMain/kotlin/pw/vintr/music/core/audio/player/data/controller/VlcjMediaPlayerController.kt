package pw.vintr.music.core.audio.player.data.controller

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import pw.vintr.music.core.audio.player.data.engine.AuthenticatedMediaProxy
import pw.vintr.music.core.audio.player.data.engine.VlcjPlaybackAuthOptions
import pw.vintr.music.core.audio.player.data.engine.VlcjPlaybackCore
import pw.vintr.music.core.audio.player.domain.controller.MediaPlayerController
import pw.vintr.music.core.audio.player.domain.controller.PlaybackMediaItem
import pw.vintr.music.core.audio.player.domain.model.config.PlayerRepeatMode
import pw.vintr.music.core.audio.player.domain.model.config.PlayerShuffleMode
import uk.co.caprica.vlcj.player.base.MediaPlayer
import uk.co.caprica.vlcj.player.base.MediaPlayerEventAdapter
import java.util.logging.Level
import java.util.logging.Logger
import kotlin.random.Random

class VlcjMediaPlayerController(
    private val playbackCore: VlcjPlaybackCore,
    private val playbackAuthOptions: VlcjPlaybackAuthOptions,
    private val mediaProxy: AuthenticatedMediaProxy,
) : MediaPlayerController {

    private val logger = Logger.getLogger(VlcjMediaPlayerController::class.java.name)

    private val eventSink = MutableSharedFlow<Unit>(extraBufferCapacity = 64)
    override val events: Flow<Unit> = eventSink.asSharedFlow()

    private val mediaItems = mutableListOf<PlaybackMediaItem>()
    private var currentIndex: Int = -1
    private var buffering = false
    private var hasPlaybackError = false
    private var hasReachedPlaying = false

    override var repeatMode: PlayerRepeatMode = PlayerRepeatMode.OFF
    override var shuffleMode: PlayerShuffleMode = PlayerShuffleMode.OFF

    private var volumeInternal: Float = 1f

    override var volume: Float
        get() = volumeInternal
        set(value) {
            volumeInternal = value.coerceIn(0f, 1f)
            playbackCore.withPlayer { player ->
                player.audio().setVolume((volumeInternal * VLC_VOLUME_MAX).toInt())
            }
        }

    private val mediaPlayerListener = object : MediaPlayerEventAdapter() {
        override fun playing(mediaPlayer: MediaPlayer) {
            buffering = false
            hasPlaybackError = false
            hasReachedPlaying = true
            emitEvent()
        }

        override fun paused(mediaPlayer: MediaPlayer) {
            emitEvent()
        }

        override fun stopped(mediaPlayer: MediaPlayer) {
            buffering = false
            emitEvent()
        }

        override fun finished(mediaPlayer: MediaPlayer) {
            mediaPlayer.submit {
                // m4a over broken HTTP seek often "finishes" instantly without ever playing.
                // Do not cascade through the whole session in that case.
                if (!hasReachedPlaying) {
                    buffering = false
                    hasPlaybackError = true
                    logPlaybackFailure(mediaPlayer, reason = "finished before playing (likely demux/seek failure)")
                    emitEvent()
                    return@submit
                }
                handleTrackEnded()
            }
        }

        override fun buffering(mediaPlayer: MediaPlayer, newCache: Float) {
            buffering = newCache < 100f
            if (buffering) {
                hasPlaybackError = false
            }
            emitEvent()
        }

        override fun lengthChanged(mediaPlayer: MediaPlayer, newLength: Long) {
            if (newLength > 0L) {
                buffering = false
                hasPlaybackError = false
            }
            emitEvent()
        }

        override fun error(mediaPlayer: MediaPlayer) {
            buffering = false
            hasPlaybackError = true
            logPlaybackFailure(mediaPlayer, reason = "mediaPlayer.error event")
            emitEvent()
        }

        override fun timeChanged(mediaPlayer: MediaPlayer, newTime: Long) {
            emitEvent()
        }
    }

    override suspend fun connect() {
        if (!playbackCore.initialize()) return
        mediaProxy.ensureStarted()
        playbackCore.withPlayer { player ->
            player.events().addMediaPlayerEventListener(mediaPlayerListener)
        }
        emitEvent()
    }

    override fun release() {
        playbackCore.withPlayer { player ->
            player.events().removeMediaPlayerEventListener(mediaPlayerListener)
        }
        playbackCore.release()
        mediaProxy.stop()
        mediaItems.clear()
        currentIndex = -1
        buffering = false
        hasPlaybackError = false
    }

    override fun setMediaItems(items: List<PlaybackMediaItem>, startIndex: Int, startPositionMs: Long) {
        mediaItems.clear()
        mediaItems.addAll(items)
        currentIndex = startIndex.coerceIn(0, (items.size - 1).coerceAtLeast(0))
        if (items.isEmpty()) {
            playbackCore.withPlayer { it.controls().stop() }
        } else {
            playIndex(currentIndex, startPositionMs)
        }
        emitEvent()
    }

    override fun addMediaItems(index: Int, items: List<PlaybackMediaItem>) {
        if (items.isEmpty()) return
        val insertAt = index.coerceIn(0, mediaItems.size)
        mediaItems.addAll(insertAt, items)
        if (currentIndex >= insertAt) currentIndex += items.size
        emitEvent()
    }

    override fun addMediaItems(items: List<PlaybackMediaItem>) {
        addMediaItems(mediaItems.size, items)
    }

    override fun moveMediaItem(fromIndex: Int, toIndex: Int) {
        if (fromIndex !in mediaItems.indices || toIndex !in mediaItems.indices || fromIndex == toIndex) return
        val item = mediaItems.removeAt(fromIndex)
        mediaItems.add(toIndex, item)
        currentIndex = when {
            currentIndex == fromIndex -> toIndex
            fromIndex < currentIndex && toIndex >= currentIndex -> currentIndex - 1
            fromIndex > currentIndex && toIndex <= currentIndex -> currentIndex + 1
            else -> currentIndex
        }
        emitEvent()
    }

    override fun clearMediaItems() {
        mediaItems.clear()
        currentIndex = -1
        playbackCore.withPlayer { it.controls().stop() }
        emitEvent()
    }

    override fun play() {
        playbackCore.withPlayer { player ->
            val currentMediaId = currentMediaItemId
            if (currentMediaId == null && mediaItems.isNotEmpty()) {
                playIndex(currentIndex.coerceAtLeast(0), 0L)
            } else {
                player.controls().play()
            }
        }
        emitEvent()
    }

    override fun pause() {
        playbackCore.withPlayer { it.controls().pause() }
        emitEvent()
    }

    override fun stop() {
        playbackCore.withPlayer {
            it.controls().stop()
            it.controls().setTime(0L)
        }
        emitEvent()
    }

    override fun seekTo(positionMs: Long) {
        playbackCore.withPlayer { it.controls().setTime(positionMs.coerceAtLeast(0L)) }
        emitEvent()
    }

    override fun seekTo(mediaItemIndex: Int, positionMs: Long) {
        if (mediaItemIndex !in mediaItems.indices) return
        currentIndex = mediaItemIndex
        playIndex(mediaItemIndex, positionMs)
        emitEvent()
    }

    override fun seekToPrevious() {
        if (mediaItems.isEmpty()) return
        if (currentPosition > PREVIOUS_TRACK_THRESHOLD_MS) {
            seekTo(0L)
            return
        }
        resolvePreviousIndex()?.let { index ->
            currentIndex = index
            playIndex(index, 0L)
        }
        emitEvent()
    }

    override fun seekToNext() {
        if (mediaItems.isEmpty()) return
        resolveNextIndex()?.let { index ->
            currentIndex = index
            playIndex(index, 0L)
        } ?: playbackCore.withPlayer { it.controls().pause() }
        emitEvent()
    }

    override val currentMediaItemId: String?
        get() = mediaItems.getOrNull(currentIndex)?.mediaId

    override val currentPosition: Long
        get() = playbackCore.mediaPlayer?.status()?.time() ?: 0L

    override val duration: Long
        get() = playbackCore.mediaPlayer?.status()?.length() ?: 0L

    override val isPlaying: Boolean
        get() = playbackCore.mediaPlayer?.status()?.isPlaying == true

    override val isLoading: Boolean
        get() = !hasPlaybackError && (
            buffering ||
                (playbackCore.isAvailable && mediaItems.isNotEmpty() && duration <= 0L && isPlaying.not())
            )

    override val mediaItemCount: Int
        get() = mediaItems.size

    private fun playIndex(index: Int, positionMs: Long) {
        val item = mediaItems.getOrNull(index) ?: return
        currentIndex = index
        buffering = true
        hasPlaybackError = false
        hasReachedPlaying = false
        playbackCore.clearNativeLogBuffer()
        playbackCore.withPlayer { player ->
            player.controls().stop()
            // LibVLC cannot send Bearer headers reliably — stream via Range-capable localhost proxy.
            val playableUri = mediaProxy.proxyUrl(item.mediaId, item.uri)
            val demuxOptions = mediaProxy.demuxOptionsFor(item.uri)
            logger.log(
                Level.INFO,
                "Starting VLC mediaId=${item.mediaId}; ${playbackAuthOptions.describeAuthPresence()}; " +
                    "playableUri=$playableUri; demux=${demuxOptions.toList()}; upstream=${item.uri}",
            )
            val started = player.media().play(playableUri, *demuxOptions)
            if (!started) {
                buffering = false
                hasPlaybackError = true
                logPlaybackFailure(player, reason = "media().play returned false")
            } else if (positionMs > 0L) {
                player.controls().setTime(positionMs)
            }
        }
    }

    private fun logPlaybackFailure(mediaPlayer: MediaPlayer, reason: String) {
        val item = mediaItems.getOrNull(currentIndex)
        val status = runCatching {
            val s = mediaPlayer.status()
            "state=${s.state()}, playable=${s.isPlayable}, length=${s.length()}"
        }.getOrElse { "status unavailable: ${it.message}" }
        val nativeLogs = playbackCore.snapshotNativeLogs()
        val httpProbe = item?.uri?.let(playbackAuthOptions::diagnoseHttp) ?: "no uri"
        logger.log(
            Level.WARNING,
            buildString {
                append("VLC playback error (")
                append(reason)
                append("): mediaId=")
                append(item?.mediaId)
                append("; ")
                append(playbackAuthOptions.describeAuthPresence())
                append("; ")
                append(status)
                append("; uri=")
                append(item?.uri)
                append("; probe=")
                append(httpProbe)
                if (nativeLogs.isEmpty()) {
                    append("; nativeLogs=<empty>")
                } else {
                    append("; nativeLogs=\n")
                    nativeLogs.forEach { line ->
                        append("  ")
                        append(line)
                        append('\n')
                    }
                }
            },
        )
    }

    private fun handleTrackEnded() {
        when (repeatMode) {
            PlayerRepeatMode.ON_SINGLE -> {
                seekTo(0L)
                play()
            }
            else -> {
                val next = resolveNextIndex()
                if (next == null) {
                    pause()
                } else {
                    currentIndex = next
                    playIndex(next, 0L)
                    play()
                }
            }
        }
        emitEvent()
    }

    private fun resolveNextIndex(): Int? {
        val count = mediaItems.size
        if (count == 0 || currentIndex < 0) return null
        if (repeatMode == PlayerRepeatMode.ON_SINGLE) return currentIndex
        if (shuffleMode == PlayerShuffleMode.ON) {
            if (count == 1) {
                return if (repeatMode == PlayerRepeatMode.ON_SESSION) currentIndex else null
            }
            var candidate = currentIndex
            while (candidate == currentIndex) {
                candidate = Random.nextInt(count)
            }
            return candidate
        }
        val sequentialNext = currentIndex + 1
        return when {
            sequentialNext < count -> sequentialNext
            repeatMode == PlayerRepeatMode.ON_SESSION -> 0
            else -> null
        }
    }

    private fun resolvePreviousIndex(): Int? {
        val count = mediaItems.size
        if (count == 0 || currentIndex < 0) return null
        if (shuffleMode == PlayerShuffleMode.ON) {
            var candidate = currentIndex
            while (candidate == currentIndex) {
                candidate = Random.nextInt(count)
            }
            return candidate
        }
        val sequentialPrevious = currentIndex - 1
        return when {
            sequentialPrevious >= 0 -> sequentialPrevious
            repeatMode == PlayerRepeatMode.ON_SESSION -> count - 1
            else -> currentIndex
        }
    }

    private fun emitEvent() {
        eventSink.tryEmit(Unit)
    }

    companion object {
        private const val PREVIOUS_TRACK_THRESHOLD_MS = 3_000L
        private const val VLC_VOLUME_MAX = 100
    }
}
