package pw.vintr.music.core.audio.player.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSourceBitmapLoader
import androidx.media3.datasource.DataSourceBitmapLoader.DEFAULT_EXECUTOR_SERVICE
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.session.DefaultMediaNotificationProvider
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import pw.vintr.music.core.audio.equalizer.domain.interactor.EqualizerInteractor
import pw.vintr.music.core.audio.player.data.mapper.toCacheObject
import pw.vintr.music.core.audio.player.data.mapper.toMediaItems
import pw.vintr.music.core.audio.player.data.mapper.toModel
import pw.vintr.music.core.audio.player.domain.mapper.toPlaybackMediaItem
import pw.vintr.music.core.audio.player.data.session.AudioSessionRepository
import pw.vintr.music.core.audio.player.domain.model.session.PlayerSessionModel
import pw.vintr.music.core.audio.player.domain.repository.PlayerSessionRepository
import pw.vintr.music.core.data.library.media.MediaServerBaseUrlProvider
import pw.vintr.music.core.domain.library.repository.TrackRepository

class VintrMusicService : MediaSessionService(), KoinComponent {

    companion object {
        const val OPEN_APP_REQUEST_CODE = 10768
        private const val TRACKS_LOAD_THRESHOLD = 3
    }

    private var mediaSession: MediaSession? = null

    private var isLoadingNextPage = false
    private var loadNextPageJob: Job? = null

    private val okHttpClient: OkHttpClient by inject()
    private val mediaSessionConfig: MediaSessionConfig by inject()
    private val trackRepository: TrackRepository by inject()
    private val mediaServerBaseUrlProvider: MediaServerBaseUrlProvider by inject()
    private val audioSessionRepository: AudioSessionRepository by inject()
    private val equalizerInteractor: EqualizerInteractor by inject()
    private val playerSessionRepository: PlayerSessionRepository by inject()

    private val noisyAudioStreamReceiver = BecomingNoisyReceiver()
    private val noisyAudioIntentFilter = IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY)

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = mediaSession

    @UnstableApi
    override fun onCreate() {
        super.onCreate()

        val notificationProvider = DefaultMediaNotificationProvider
            .Builder(applicationContext)
            .build()

        notificationProvider.setSmallIcon(mediaSessionConfig.notificationIconResId)
        setMediaNotificationProvider(notificationProvider)

        val dataSource = OkHttpDataSource.Factory(okHttpClient)

        val player = ExoPlayer.Builder(this)
            .setMediaSourceFactory(DefaultMediaSourceFactory(dataSource))
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                    .build(),
                true,
            )
            .build()

        mediaSession = MediaSession.Builder(this, player)
            .setSessionActivity(mediaSessionConfig.sessionActivityPendingIntent)
            .setBitmapLoader(
                DataSourceBitmapLoader(
                    DEFAULT_EXECUTOR_SERVICE.get(),
                    dataSource,
                ),
            )
            .build()

        bindAudioSession(player.audioSessionId)
        registerReceiver(noisyAudioStreamReceiver, noisyAudioIntentFilter)
        setupPlayerListener()
    }

    private fun bindAudioSession(audioSessionId: Int) {
        if (audioSessionId == C.AUDIO_SESSION_ID_UNSET || audioSessionId <= 0) return
        audioSessionRepository.setSessionId(audioSessionId)
        equalizerInteractor.initAsync()
    }

    private fun setupPlayerListener() {
        mediaSession?.player?.addListener(object : Player.Listener {
            override fun onAudioSessionIdChanged(audioSessionId: Int) {
                bindAudioSession(audioSessionId)
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                checkAndLoadNextPageIfNeeded()
            }

            override fun onPositionDiscontinuity(
                oldPosition: Player.PositionInfo,
                newPosition: Player.PositionInfo,
                reason: Int,
            ) {
                if (reason == Player.DISCONTINUITY_REASON_SEEK) {
                    checkAndLoadNextPageIfNeeded()
                }
            }

            override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
                checkAndLoadNextPageIfNeeded()
            }
        })
    }

    private fun checkAndLoadNextPageIfNeeded() {
        val player = mediaSession?.player ?: return

        if (isLoadingNextPage || player.currentMediaItem == null) return

        val remainingTracks = player.mediaItemCount - player.currentMediaItemIndex - 1
        if (remainingTracks <= TRACKS_LOAD_THRESHOLD) {
            loadNextPageJob?.cancel()
            loadNextPageJob = CoroutineScope(Dispatchers.IO).launch {
                isLoadingNextPage = true
                try {
                    loadNextPage()
                } catch (e: Exception) {
                    e.printStackTrace()
                } finally {
                    isLoadingNextPage = false
                }
            }
        }
    }

    private suspend fun loadNextPage() {
        val sessionToLoad = getCurrentSession()

        if (sessionToLoad is PlayerSessionModel.Paged && sessionToLoad.canLoadNext) {
            val nextPageTracks = trackRepository.getTracksPage(
                urlString = sessionToLoad.nextPageUrl,
                params = sessionToLoad.nextPageParams,
            )

            val actualSession = getCurrentSession()
            if (
                actualSession is PlayerSessionModel.Paged &&
                actualSession.sessionStateKey == sessionToLoad.sessionStateKey
            ) {
                withContext(Dispatchers.Main) {
                    val updatedActualSession = actualSession.insertNextPage(nextPageTracks.data)
                    playerSessionRepository.savePlayerSession(updatedActualSession.toCacheObject())
                    mediaSession?.player?.addMediaItems(
                        nextPageTracks.data.map { it.toPlaybackMediaItem() }.toMediaItems(),
                    )
                }
            }
        }
    }

    private suspend fun getCurrentSession() = playerSessionRepository
        .getPlayerSession()
        ?.toModel(mediaServerBaseUrlProvider)

    override fun onDestroy() {
        loadNextPageJob?.cancel()
        mediaSession?.run {
            player.release()
            release()
            mediaSession = null
        }
        unregisterReceiver(noisyAudioStreamReceiver)
        super.onDestroy()
    }

    inner class BecomingNoisyReceiver : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == AudioManager.ACTION_AUDIO_BECOMING_NOISY) {
                mediaSession?.player?.pause()
            }
        }
    }
}