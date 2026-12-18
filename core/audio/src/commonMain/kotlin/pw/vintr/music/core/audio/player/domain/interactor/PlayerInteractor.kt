package pw.vintr.music.core.audio.player.domain.interactor

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import pw.vintr.music.core.audio.player.domain.controller.AudioRouteChecker
import pw.vintr.music.core.audio.player.domain.controller.MediaPlayerController
import pw.vintr.music.core.audio.player.domain.mapper.toPlaybackMediaItem
import pw.vintr.music.core.audio.player.domain.model.config.PlayerRepeatMode
import pw.vintr.music.core.audio.player.domain.model.config.PlayerShuffleMode
import pw.vintr.music.core.audio.player.domain.model.session.PlayerSessionModel
import pw.vintr.music.core.audio.player.domain.model.state.PlayerProgressModel
import pw.vintr.music.core.audio.player.domain.model.state.PlayerStateHolderModel
import pw.vintr.music.core.audio.player.domain.model.state.PlayerStatusModel
import pw.vintr.music.core.audio.player.domain.repository.PlayerConfigRepository
import pw.vintr.music.core.audio.player.domain.repository.PlayerSessionRepository
import pw.vintr.music.core.tools.extension.reorder
import pw.vintr.music.core.audio.player.data.mapper.toCacheObject
import pw.vintr.music.core.audio.player.data.mapper.toModel
import pw.vintr.music.core.data.library.media.MediaServerBaseUrlProvider
import pw.vintr.music.core.domain.base.BaseInteractor
import pw.vintr.music.core.domain.library.model.album.AlbumModel
import pw.vintr.music.core.domain.library.model.artist.ArtistModel
import pw.vintr.music.core.domain.library.model.track.TrackModel
import pw.vintr.music.core.domain.settings.repository.SettingsRepository

class PlayerInteractor(
    private val mediaPlayerController: MediaPlayerController,
    private val audioRouteChecker: AudioRouteChecker,
    private val playerSessionRepository: PlayerSessionRepository,
    private val playerConfigRepository: PlayerConfigRepository,
    private val settingsRepository: SettingsRepository,
    private val mediaServerBaseUrlProvider: MediaServerBaseUrlProvider,
) : BaseInteractor() {

    private val playerSnapshotFlow = MutableStateFlow(
        PlayerSnapshot(
            repeatMode = PlayerRepeatMode.getByCode(playerConfigRepository.getRepeatMode()),
            shuffleMode = PlayerShuffleMode.getByCode(playerConfigRepository.getShuffleMode()),
        ),
    )

    private val _askPlaySpeakersEvent = Channel<suspend () -> Unit>()
    val askPlaySpeakersEvent by lazy { _askPlaySpeakersEvent.receiveAsFlow() }

    val playerState = combine(
        playerSessionRepository.getPlayerSessionFlow(),
        playerSnapshotFlow,
    ) { sessionCache, snapshot ->
        val session = sessionCache?.toModel(mediaServerBaseUrlProvider) ?: PlayerSessionModel.Empty
        val track = session.tracks.find { it.md5 == snapshot.mediaId }

        PlayerStateHolderModel(
            session = session,
            currentTrack = track,
            status = snapshot.status,
            repeatMode = snapshot.repeatMode,
            shuffleMode = snapshot.shuffleMode,
        )
    }.shareIn(scope = this, started = SharingStarted.Lazily, replay = 1)

    val playProgressState = flow {
        while (isActive) {
            val mediaId = mediaPlayerController.currentMediaItemId
            val position = mediaPlayerController.currentPosition.toFloat()
            val duration = mediaPlayerController.duration.toFloat()

            if (position >= 0 && duration >= 0) {
                emit(
                    PlayerProgressModel(
                        progress = position,
                        duration = duration,
                        mediaId = mediaId,
                        isLoading = !mediaPlayerController.isPlaying && mediaPlayerController.isLoading,
                    ),
                )
            }
            delay(timeMillis = 500)
        }
    }.shareIn(scope = this, started = SharingStarted.Lazily, replay = 1)

    init {
        launch {
            mediaPlayerController.connect()
            mediaPlayerController.repeatMode = playerSnapshotFlow.value.repeatMode
            mediaPlayerController.shuffleMode = playerSnapshotFlow.value.shuffleMode
            mediaPlayerController.events.collect { onPlayerEvent() }
        }
    }

    private fun onPlayerEvent() {
        val mediaId = mediaPlayerController.currentMediaItemId
        val status = when {
            mediaId != null && mediaPlayerController.isPlaying -> PlayerStatusModel.PLAYING
            mediaId != null && mediaPlayerController.isLoading -> PlayerStatusModel.LOADING
            mediaId != null -> PlayerStatusModel.PAUSED
            mediaPlayerController.isLoading -> PlayerStatusModel.LOADING
            else -> PlayerStatusModel.IDLE
        }

        playerSnapshotFlow.update { snapshot ->
            snapshot.copy(
                mediaId = mediaId,
                status = status,
            )
        }
    }

    suspend fun getCurrentSession(): PlayerSessionModel? {
        return playerSessionRepository.getPlayerSession()?.toModel(mediaServerBaseUrlProvider)
    }

    suspend fun playFlowSession(sessionId: String, totalCount: Int, tracks: List<TrackModel>) {
        playSession(
            session = PlayerSessionModel.Flow(
                sessionId = sessionId,
                totalCount = totalCount,
                tracks = tracks,
            ),
            startIndex = 0,
        )
    }

    suspend fun playAlbum(
        tracks: List<TrackModel>,
        album: AlbumModel,
        startIndex: Int = 0,
    ) {
        playSession(
            session = PlayerSessionModel.Album(
                album = album,
                tracks = tracks,
            ),
            startIndex = startIndex,
        )
    }

    suspend fun playArtist(
        tracks: List<TrackModel>,
        artist: ArtistModel,
        sessionId: String,
        totalCount: Int,
        startIndex: Int = 0,
    ) {
        playSession(
            session = PlayerSessionModel.Artist(
                artist = artist,
                sessionId = sessionId,
                totalCount = totalCount,
                tracks = tracks,
            ),
            startIndex = startIndex,
        )
    }

    suspend fun playPlaylist(
        tracks: List<TrackModel>,
        playlistId: String,
        startIndex: Int = 0,
    ) {
        playSession(
            session = PlayerSessionModel.Playlist(
                playlistId = playlistId,
                tracks = tracks,
            ),
            startIndex = startIndex,
        )
    }

    suspend fun playQueue(tracks: List<TrackModel>, startIndex: Int = 0) {
        playSession(
            session = PlayerSessionModel.Custom(tracks),
            startIndex = startIndex,
        )
    }

    private suspend fun playSession(session: PlayerSessionModel, startIndex: Int) {
        withAskPlaySpeakers {
            mediaPlayerController.stop()
            playerSessionRepository.savePlayerSession(session.toCacheObject())

            mediaPlayerController.setMediaItems(
                items = session.tracks.map { it.toPlaybackMediaItem() },
                startIndex = startIndex,
                startPositionMs = 0,
            )
            mediaPlayerController.play()
        }
    }

    suspend fun setPlayNext(tracks: List<TrackModel>) {
        playerSessionRepository.getPlayerSession()?.let { session ->
            val hasNoMediaItems = mediaPlayerController.hasNoItems()
            val currentSessionModel = session.toModel(mediaServerBaseUrlProvider)

            val currentPlayingIndex = session.tracks
                .indexOfFirst { it.md5 == mediaPlayerController.currentMediaItemId }
                .takeIf { it != -1 } ?: 0
            val newItemsStartIndex = currentPlayingIndex + 1

            val modifiedSession = currentSessionModel
                .toCustomSession()
                .let { customSession ->
                    val newTrackList = if (hasNoMediaItems || customSession.isEmpty()) {
                        tracks
                    } else {
                        customSession.tracks
                            .toMutableList()
                            .apply { addAll(newItemsStartIndex, tracks) }
                    }

                    customSession.copy(tracks = newTrackList)
                }

            playerSessionRepository.savePlayerSession(
                session = modifiedSession.toCacheObject()
            )
            mediaPlayerController.addMediaItems(
                index = newItemsStartIndex,
                items = tracks.map { it.toPlaybackMediaItem() }
            )

            if (hasNoMediaItems) {
                resume()
            }
        }
    }

    suspend fun addToQueue(tracks: List<TrackModel>) {
        playerSessionRepository.getPlayerSession()?.let { session ->
            val hasNoMediaItems = mediaPlayerController.hasNoItems()
            val currentSessionModel = session.toModel(mediaServerBaseUrlProvider)
            val modifiedSession = currentSessionModel
                .toCustomSession()
                .let { customSession ->
                    val newTrackList = if (hasNoMediaItems || customSession.isEmpty()) {
                        tracks
                    } else {
                        customSession.tracks + tracks
                    }

                    customSession.copy(tracks = newTrackList)
                }

            playerSessionRepository.savePlayerSession(session = modifiedSession.toCacheObject())
            mediaPlayerController.addMediaItems(tracks.map { it.toPlaybackMediaItem() })

            if (hasNoMediaItems) {
                resume()
            }
        }
    }

    suspend fun reorder(fromIndex: Int, toIndex: Int) {
        playerSessionRepository.getPlayerSession()?.let { session ->
            val hasNoMediaItems = mediaPlayerController.hasNoItems()
            val currentSessionModel = session.toModel(mediaServerBaseUrlProvider)
            val modifiedSession = currentSessionModel
                .toCustomSession()
                .let { customSession ->
                    val newTrackList = if (hasNoMediaItems || customSession.isEmpty()) {
                        listOf()
                    } else {
                        customSession.tracks.reorder(fromIndex, toIndex)
                    }

                    customSession.copy(tracks = newTrackList)
                }

            playerSessionRepository.savePlayerSession(session = modifiedSession.toCacheObject())
            mediaPlayerController.moveMediaItem(fromIndex, toIndex)
        }
    }

    fun pause() {
        mediaPlayerController.pause()
    }

    fun resume() {
        launch {
            withAskPlaySpeakers {
                mediaPlayerController.play()
            }
        }
    }

    fun backward() {
        mediaPlayerController.seekToPrevious()
    }

    fun forward() {
        mediaPlayerController.seekToNext()
    }

    fun seekTo(position: Long) {
        mediaPlayerController.seekTo(position)
    }

    fun seekToTrack(trackIndex: Int, autoPlay: Boolean = true) {
        mediaPlayerController.seekTo(trackIndex, 0L)

        if (!mediaPlayerController.isPlaying && autoPlay) {
            mediaPlayerController.play()
        }
    }

    fun setRepeatMode(repeatMode: PlayerRepeatMode) {
        playerConfigRepository.setRepeatMode(repeatMode.ordinal)
        mediaPlayerController.repeatMode = repeatMode
        playerSnapshotFlow.update { snapshot -> snapshot.copy(repeatMode = repeatMode) }
    }

    fun setShuffleMode(shuffleMode: PlayerShuffleMode) {
        playerConfigRepository.setShuffleMode(shuffleMode.ordinal)
        mediaPlayerController.shuffleMode = shuffleMode
        playerSnapshotFlow.update { snapshot -> snapshot.copy(shuffleMode = shuffleMode) }
    }

    fun getVolume(): Float = mediaPlayerController.volume

    fun setVolume(volume: Float) {
        mediaPlayerController.volume = volume.coerceIn(0f, 1f)
    }

    suspend fun destroySession() {
        mediaPlayerController.stop()
        mediaPlayerController.clearMediaItems()
        playerSessionRepository.removePlayerSession()
    }

    override fun close() {
        mediaPlayerController.release()
        super.close()
    }

    data class PlayerSnapshot(
        val mediaId: String? = null,
        val status: PlayerStatusModel = PlayerStatusModel.IDLE,
        val repeatMode: PlayerRepeatMode = PlayerRepeatMode.OFF,
        val shuffleMode: PlayerShuffleMode = PlayerShuffleMode.OFF,
    )

    private suspend fun withAskPlaySpeakers(action: suspend () -> Unit) {
        if (!mediaPlayerController.isPlaying && needSpeakersWarning()) {
            _askPlaySpeakersEvent.send(action)
        } else {
            action()
        }
    }

    private fun needSpeakersWarning(): Boolean {
        return settingsRepository.getNeedSpeakerNotification() &&
                !audioRouteChecker.hasExternalAudioOutput()
    }
}
