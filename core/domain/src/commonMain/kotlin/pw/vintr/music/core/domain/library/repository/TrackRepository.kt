package pw.vintr.music.core.domain.library.repository

import pw.vintr.music.core.domain.library.model.track.TrackModel
import pw.vintr.music.core.domain.pagination.model.PageModel

interface TrackRepository {
    suspend fun getTracksPage(
        urlString: String,
        params: Map<String, Any>,
    ): PageModel<TrackModel>

    suspend fun getShuffledTracksPage(
        sessionId: String,
        offset: Int,
        limit: Int,
        artist: String? = null,
    ): PageModel<TrackModel>

    suspend fun getTracksByAlbum(
        artist: String,
        album: String,
    ): List<TrackModel>
}