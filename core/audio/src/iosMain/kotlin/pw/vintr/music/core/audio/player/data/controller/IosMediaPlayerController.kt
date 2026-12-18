package pw.vintr.music.core.audio.player.data.controller

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryPlayback
import platform.AVFoundation.AVPlayer
import platform.AVFoundation.AVPlayerItem
import platform.AVFoundation.AVPlayerItemDidPlayToEndTimeNotification
import platform.AVFoundation.AVPlayerItemStatusFailed
import platform.AVFoundation.AVPlayerItemStatusReadyToPlay
import platform.AVFoundation.AVPlayerItemStatusUnknown
import platform.AVFoundation.AVPlayerTimeControlStatusWaitingToPlayAtSpecifiedRate
import platform.CoreMedia.CMTimeGetSeconds
import platform.CoreMedia.CMTimeMake
import platform.CoreMedia.CMTimeMakeWithSeconds
import platform.Foundation.NSNotificationCenter
import platform.Foundation.NSOperationQueue
import platform.Foundation.NSURL
import platform.MediaPlayer.MPMediaItemPropertyAlbumTitle
import platform.MediaPlayer.MPMediaItemPropertyArtist
import platform.MediaPlayer.MPMediaItemPropertyPlaybackDuration
import platform.MediaPlayer.MPMediaItemPropertyTitle
import platform.MediaPlayer.MPNowPlayingInfoCenter
import platform.MediaPlayer.MPNowPlayingInfoPropertyElapsedPlaybackTime
import platform.MediaPlayer.MPNowPlayingInfoPropertyPlaybackRate
import platform.darwin.NSObjectProtocol
import pw.vintr.music.core.audio.player.domain.controller.MediaPlayerController
import pw.vintr.music.core.audio.player.domain.controller.PlaybackMediaItem
import pw.vintr.music.core.audio.player.domain.model.config.PlayerRepeatMode
import pw.vintr.music.core.audio.player.domain.model.config.PlayerShuffleMode
import kotlin.math.max
import kotlin.random.Random

@OptIn(ExperimentalForeignApi::class)
class IosMediaPlayerController : MediaPlayerController {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val eventSink = MutableSharedFlow<Unit>(extraBufferCapacity = 64)
    override val events: Flow<Unit> = eventSink.asSharedFlow()

    private var player: AVPlayer? = null
    private var timeObserver: Any? = null
    private var endObserver: NSObjectProtocol? = null

    private val mediaItems = mutableListOf<PlaybackMediaItem>()
    private var currentIndex: Int = -1
    override var repeatMode: PlayerRepeatMode = PlayerRepeatMode.OFF
    override var shuffleMode: PlayerShuffleMode = PlayerShuffleMode.OFF

    override var volume: Float = 1f
        set(value) {
            field = value.coerceIn(0f, 1f)
            player?.volume = field
        }

    override suspend fun connect() {
        val session = AVAudioSession.sharedInstance()
        session.setCategory(AVAudioSessionCategoryPlayback, error = null)
        session.setActive(active = true, error = null)
        if (player == null) {
            player = AVPlayer()
            installObservers()
        }
        emitEvent()
    }

    override fun release() {
        endObserver?.let { NSNotificationCenter.defaultCenter.removeObserver(it) }
        endObserver = null
        timeObserver?.let { player?.removeTimeObserver(it) }
        timeObserver = null
        player?.pause()
        player?.replaceCurrentItemWithPlayerItem(null)
        player = null
        mediaItems.clear()
        currentIndex = -1
    }

    override fun setMediaItems(items: List<PlaybackMediaItem>, startIndex: Int, startPositionMs: Long) {
        mediaItems.clear()
        mediaItems.addAll(items)
        currentIndex = startIndex.coerceIn(0, (items.size - 1).coerceAtLeast(0))
        if (items.isNotEmpty()) {
            loadCurrentItem(startPositionMs)
        } else {
            player?.replaceCurrentItemWithPlayerItem(null)
        }
        emitEvent()
    }

    override fun addMediaItems(index: Int, items: List<PlaybackMediaItem>) {
        if (items.isEmpty()) return
        val insertAt = index.coerceIn(0, mediaItems.size)
        mediaItems.addAll(insertAt, items)
        if (currentIndex >= insertAt) {
            currentIndex += items.size
        }
        emitEvent()
    }

    override fun addMediaItems(items: List<PlaybackMediaItem>) {
        addMediaItems(mediaItems.size, items)
    }

    override fun moveMediaItem(fromIndex: Int, toIndex: Int) {
        if (fromIndex !in mediaItems.indices || toIndex !in mediaItems.indices) return
        if (fromIndex == toIndex) return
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
        player?.pause()
        player?.replaceCurrentItemWithPlayerItem(null)
        clearNowPlaying()
        emitEvent()
    }

    override fun play() {
        player?.play()
        updateNowPlaying()
        emitEvent()
    }

    override fun pause() {
        player?.pause()
        updateNowPlaying()
        emitEvent()
    }

    override fun stop() {
        player?.pause()
        seekTo(0L)
        emitEvent()
    }

    override fun seekTo(positionMs: Long) {
        val seconds = positionMs.coerceAtLeast(0L).toDouble() / 1_000.0
        player?.seekToTime(CMTimeMakeWithSeconds(seconds, preferredTimescale = 1_000))
        updateNowPlaying()
        emitEvent()
    }

    override fun seekTo(mediaItemIndex: Int, positionMs: Long) {
        if (mediaItemIndex !in mediaItems.indices) return
        currentIndex = mediaItemIndex
        loadCurrentItem(positionMs)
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
            loadCurrentItem(0L)
        }
        emitEvent()
    }

    override fun seekToNext() {
        if (mediaItems.isEmpty()) return
        resolveNextIndex()?.let { index ->
            currentIndex = index
            loadCurrentItem(0L)
        } ?: player?.pause()
        emitEvent()
    }

    override val currentMediaItemId: String?
        get() = mediaItems.getOrNull(currentIndex)?.mediaId

    override val currentPosition: Long
        get() {
            val player = player ?: return 0L
            val seconds = CMTimeGetSeconds(player.currentTime())
            if (seconds.isNaN() || seconds < 0) return 0L
            return (seconds * 1_000).toLong()
        }

    override val duration: Long
        get() {
            val item = player?.currentItem ?: return 0L
            val seconds = CMTimeGetSeconds(item.duration)
            if (seconds.isNaN() || seconds <= 0) return 0L
            return (seconds * 1_000).toLong()
        }

    override val isPlaying: Boolean
        get() = (player?.rate ?: 0f) > 0f

    override val isLoading: Boolean
        get() {
            val item = player?.currentItem
            val statusLoading = when (item?.status) {
                AVPlayerItemStatusUnknown, null -> true
                AVPlayerItemStatusFailed -> false
                AVPlayerItemStatusReadyToPlay -> false
                else -> false
            }
            val waiting = player?.timeControlStatus == AVPlayerTimeControlStatusWaitingToPlayAtSpecifiedRate
            return statusLoading || waiting
        }

    override val mediaItemCount: Int
        get() = mediaItems.size

    private fun installObservers() {
        val avPlayer = player ?: return
        timeObserver = avPlayer.addPeriodicTimeObserverForInterval(
            interval = CMTimeMake(value = 500, timescale = 1_000),
            queue = null,
        ) {
            scope.launch {
                updateNowPlaying()
                emitEvent()
            }
        }
        endObserver = NSNotificationCenter.defaultCenter.addObserverForName(
            name = AVPlayerItemDidPlayToEndTimeNotification,
            `object` = null,
            queue = NSOperationQueue.mainQueue,
        ) { notification ->
            val endedItem = notification?.`object` as? AVPlayerItem ?: return@addObserverForName
            if (endedItem != avPlayer.currentItem) return@addObserverForName
            handleTrackEnded()
        }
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
                    loadCurrentItem(0L)
                    play()
                }
            }
        }
        emitEvent()
    }

    private fun loadCurrentItem(positionMs: Long) {
        val item = mediaItems.getOrNull(currentIndex) ?: return
        val url = NSURL.URLWithString(item.uri) ?: return
        val playerItem = AVPlayerItem(uRL = url)
        player?.replaceCurrentItemWithPlayerItem(playerItem)
        if (positionMs > 0L) {
            seekTo(positionMs)
        } else {
            updateNowPlaying(item)
        }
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
            var attempts = 0
            while (candidate == currentIndex && attempts < max(1, count * 2)) {
                candidate = Random.nextInt(count)
                attempts++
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

    private fun updateNowPlaying(item: PlaybackMediaItem = mediaItems.getOrNull(currentIndex) ?: return) {
        val durationSeconds = duration.toDouble() / 1_000.0
        MPNowPlayingInfoCenter.defaultCenter().nowPlayingInfo = mapOf<Any?, Any?>(
            MPMediaItemPropertyTitle to item.title,
            MPMediaItemPropertyArtist to item.artist,
            MPMediaItemPropertyAlbumTitle to item.album,
            MPMediaItemPropertyPlaybackDuration to durationSeconds,
            MPNowPlayingInfoPropertyElapsedPlaybackTime to (currentPosition.toDouble() / 1_000.0),
            MPNowPlayingInfoPropertyPlaybackRate to if (isPlaying) 1.0 else 0.0,
        )
    }

    private fun clearNowPlaying() {
        MPNowPlayingInfoCenter.defaultCenter().nowPlayingInfo = null
    }

    private fun emitEvent() {
        eventSink.tryEmit(Unit)
    }

    companion object {
        private const val PREVIOUS_TRACK_THRESHOLD_MS = 3_000L
    }
}