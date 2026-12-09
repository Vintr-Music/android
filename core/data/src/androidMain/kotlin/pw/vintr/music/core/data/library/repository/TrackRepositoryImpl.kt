package pw.vintr.music.core.data.library.repository

import pw.vintr.music.core.data.library.mapper.toModel as trackToModel
import pw.vintr.music.core.data.library.media.MediaServerBaseUrlProvider
import pw.vintr.music.core.data.library.source.TrackRemoteDataSource
import pw.vintr.music.core.data.pagination.mapper.toModel as pageToModel
import pw.vintr.music.core.domain.library.model.track.TrackModel
import pw.vintr.music.core.domain.library.repository.TrackRepository
import pw.vintr.music.core.domain.pagination.model.PageModel

internal class TrackRepositoryImpl(
    private val remoteDataSource: TrackRemoteDataSource,
    private val baseUrlProvider: MediaServerBaseUrlProvider,
) : TrackRepository {

    private val baseUrl get() = baseUrlProvider.get()

    override suspend fun getTracksPage(
        urlString: String,
        params: Map<String, Any>,
    ): PageModel<TrackModel> = remoteDataSource
        .getTracksPage(urlString, params)
        .pageToModel { it.trackToModel(baseUrl) }

    override suspend fun getShuffledTracksPage(
        sessionId: String,
        offset: Int,
        limit: Int,
        artist: String?,
    ): PageModel<TrackModel> = remoteDataSource
        .getShuffledTracksPage(sessionId, offset, limit, artist)
        .pageToModel { it.trackToModel(baseUrl) }

    override suspend fun getTracksByAlbum(
        artist: String,
        album: String,
    ): List<TrackModel> = remoteDataSource
        .getTracksByAlbum(artist, album)
        .map { it.trackToModel(baseUrl) }
}