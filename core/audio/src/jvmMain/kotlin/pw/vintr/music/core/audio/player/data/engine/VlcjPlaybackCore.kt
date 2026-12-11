package pw.vintr.music.core.audio.player.data.engine

import uk.co.caprica.vlcj.factory.MediaPlayerFactory
import uk.co.caprica.vlcj.log.LogLevel
import uk.co.caprica.vlcj.log.NativeLog
import uk.co.caprica.vlcj.player.base.MediaPlayer
import uk.co.caprica.vlcj.player.embedded.EmbeddedMediaPlayer
import java.util.ArrayDeque
import java.util.logging.Level
import java.util.logging.Logger

/**
 * LibVLC-backed playback handle for JVM/desktop targets.
 *
 * **Native dependency:** prefers portable LibVLC from Compose app resources
 * ([BundledVlcDiscoveryDirectoryProvider]); falls back to a system install when
 * present. When natives are missing, [initialize] returns false and controllers
 * fall back to no-op behavior.
 */
class VlcjPlaybackCore {

    private val logger = Logger.getLogger(VlcjPlaybackCore::class.java.name)

    private val nativeLogLock = Any()
    private val recentNativeLogs = ArrayDeque<String>(MAX_NATIVE_LOG_LINES)

    var factory: MediaPlayerFactory? = null
        private set
    var mediaPlayer: EmbeddedMediaPlayer? = null
        private set
    private var nativeLog: NativeLog? = null

    val isAvailable: Boolean
        get() = mediaPlayer != null

    @Synchronized
    fun initialize(): Boolean {
        if (mediaPlayer != null) return true
        return try {
            BundledVlcDiscoveryDirectoryProvider.configureJnaLibraryPath()
            val createdFactory = MediaPlayerFactory(
                listOf(
                    "--no-video",
                    // Keep stderr quiet; diagnostics come from NativeLog below.
                    "--quiet",
                ),
            )
            val createdLog = createdFactory.application().newLog().also { log ->
                log.setLevel(LogLevel.WARNING)
                log.addLogListener { level, module, _, _, name, _, _, message ->
                    val line = "[$level] ${module.orEmpty()}/${name.orEmpty()}: ${message.orEmpty()}"
                    synchronized(nativeLogLock) {
                        if (recentNativeLogs.size >= MAX_NATIVE_LOG_LINES) {
                            recentNativeLogs.removeFirst()
                        }
                        recentNativeLogs.addLast(line)
                    }
                    if (level == LogLevel.ERROR || level == LogLevel.WARNING) {
                        logger.log(Level.INFO, "LibVLC $line")
                    }
                }
            }
            val createdPlayer = createdFactory.mediaPlayers().newEmbeddedMediaPlayer()
            factory = createdFactory
            nativeLog = createdLog
            mediaPlayer = createdPlayer
            true
        } catch (throwable: Throwable) {
            logger.log(
                Level.WARNING,
                "LibVLC is unavailable; JVM audio playback is disabled until native libraries are installed.",
                throwable,
            )
            release()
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
            nativeLog?.release()
        } catch (_: Throwable) {
        }
        try {
            factory?.release()
        } catch (_: Throwable) {
        }
        mediaPlayer = null
        nativeLog = null
        factory = null
        synchronized(nativeLogLock) {
            recentNativeLogs.clear()
        }
    }

    fun clearNativeLogBuffer() {
        synchronized(nativeLogLock) {
            recentNativeLogs.clear()
        }
    }

    fun snapshotNativeLogs(): List<String> {
        synchronized(nativeLogLock) {
            return recentNativeLogs.toList()
        }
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

    companion object {
        private const val MAX_NATIVE_LOG_LINES = 40
    }
}
