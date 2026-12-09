package pw.vintr.music.core.audio.player.data.engine

import uk.co.caprica.vlcj.factory.MediaPlayerFactory
import uk.co.caprica.vlcj.player.base.MediaPlayer
import uk.co.caprica.vlcj.player.embedded.EmbeddedMediaPlayer
import java.util.logging.Level
import java.util.logging.Logger

/**
 * LibVLC-backed playback handle for JVM/desktop targets.
 *
 * **Native dependency:** [MediaPlayerFactory] requires a system LibVLC install
 * (see https://www.videolan.org/vlc/). When native libraries are missing,
 * [initialize] returns false and controllers fall back to no-op behavior.
 */
class VlcjPlaybackCore {

    private val logger = Logger.getLogger(VlcjPlaybackCore::class.java.name)

    var factory: MediaPlayerFactory? = null
        private set
    var mediaPlayer: EmbeddedMediaPlayer? = null
        private set

    val isAvailable: Boolean
        get() = mediaPlayer != null

    @Synchronized
    fun initialize(): Boolean {
        if (mediaPlayer != null) return true
        return try {
            val createdFactory = MediaPlayerFactory(
                listOf(
                    "--no-video",
                    "--quiet",
                ),
            )
            val createdPlayer = createdFactory.mediaPlayers().newEmbeddedMediaPlayer()
            factory = createdFactory
            mediaPlayer = createdPlayer
            true
        } catch (throwable: Throwable) {
            logger.log(
                Level.WARNING,
                "LibVLC is unavailable; JVM audio playback is disabled until native libraries are installed.",
                throwable,
            )
            factory?.release()
            factory = null
            mediaPlayer = null
            false
        }
    }

    @Synchronized
    fun release() {
        try {
            mediaPlayer?.controls()?.stop()
            mediaPlayer?.release()
        } catch (_: Throwable) {
        }
        try {
            factory?.release()
        } catch (_: Throwable) {
        }
        mediaPlayer = null
        factory = null
    }

    fun withPlayer(block: (EmbeddedMediaPlayer) -> Unit) {
        mediaPlayer?.let(block)
    }

    fun withFactory(block: (MediaPlayerFactory) -> Unit) {
        factory?.let(block)
    }

    fun withMediaPlayerBase(block: (MediaPlayer) -> Unit) {
        mediaPlayer?.let(block)
    }
}