package pw.vintr.music.core.audio.player.domain.model.session

import pw.vintr.music.core.domain.library.config.LibraryConfig
import pw.vintr.music.core.domain.library.model.album.AlbumModel
import pw.vintr.music.core.domain.library.model.artist.ArtistModel
import pw.vintr.music.core.domain.library.model.track.TrackModel
import pw.vintr.music.core.tools.encoding.urlEncode

sealed class PlayerSessionModel {

    companion object {
        private const val QUEUE_TRACKS_LIMIT = 8000
    }

    abstract class Paged : PlayerSessionModel() {

        abstract val sessionStateKey: String

        abstract val totalCount: Int

        abstract val nextPageUrl: String

        abstract val nextPageParams: Map<String, Any>

        val canLoadNext: Boolean
            get() = tracks.size < QUEUE_TRACKS_LIMIT && tracks.size < totalCount

        val nextOffset: Int
            get() = tracks.size

        abstract fun insertNextPage(newPageTracks: List<TrackModel>): Paged
    }

    abstract val tracks: List<TrackModel>

    abstract fun toCustomSession(): Custom

    fun isEmpty() = tracks.isEmpty()

    data object Empty : PlayerSessionModel() {
        override val tracks: List<TrackModel> = listOf()

        override fun toCustomSession(): Custom = Custom(listOf())
    }

    data class Album(
        val album: AlbumModel,
        override val tracks: List<TrackModel>,
    ) : PlayerSessionModel() {

        override fun toCustomSession() = Custom(tracks)
    }

    data class Artist(
        val artist: ArtistModel,
        val sessionId: String,
        override val tracks: List<TrackModel>,
        override val totalCount: Int,
    ) : Paged() {

        override val sessionStateKey: String = sessionId + nextOffset.toString()

        override val nextPageUrl: String = "api/library/tracks/shuffled"

        override val nextPageParams: Map<String, Any> = mapOf(
            "seed" to sessionId,
            "offset" to nextOffset,
            "limit" to LibraryConfig.TRACKS_PAGE_SIZE,
            "artist" to artist.name.urlEncode(),
        )

        override fun toCustomSession() = Custom(tracks)

        override fun insertNextPage(newPageTracks: List<TrackModel>): Paged = copy(
            tracks = tracks + newPageTracks,
        )
    }

    data class Playlist(
        val playlistId: String,
        override val tracks: List<TrackModel>,
    ) : PlayerSessionModel() {

        override fun toCustomSession() = Custom(tracks)
    }

    data class Flow(
        val sessionId: String,
        override val totalCount: Int,
        override val tracks: List<TrackModel>,
    ) : Paged() {

        override val sessionStateKey: String = sessionId + nextOffset.toString()

        override val nextPageUrl: String = "api/library/tracks/shuffled"

        override val nextPageParams: Map<String, Any> = mapOf(
            "seed" to sessionId,
            "offset" to nextOffset,
            "limit" to LibraryConfig.TRACKS_PAGE_SIZE,
        )

        override fun toCustomSession() = Custom(tracks)

        override fun insertNextPage(newPageTracks: List<TrackModel>): Paged = copy(
            tracks = tracks + newPageTracks,
        )
    }

    data class Custom(override val tracks: List<TrackModel>) : PlayerSessionModel() {

        override fun toCustomSession() = this
    }
}