package pw.vintr.music.core.data.library.repository

import pw.vintr.music.core.data.library.mapper.toModel
import pw.vintr.music.core.data.library.media.MediaServerBaseUrlProvider
import pw.vintr.music.core.data.library.source.SearchRemoteDataSource
import pw.vintr.music.core.data.pagination.mapper.toModel as pageToModel
import pw.vintr.music.core.domain.library.model.search.SearchContent
import pw.vintr.music.core.domain.library.model.track.TrackModel
import pw.vintr.music.core.domain.library.repository.SearchRepository
import pw.vintr.music.core.domain.pagination.model.PageModel

internal class SearchRepositoryImpl(
    private val searchRemoteDataSource: SearchRemoteDataSource,
    private val baseUrlProvider: MediaServerBaseUrlProvider,
) : SearchRepository {

    private val baseUrl get() = baseUrlProvider.get()

    override suspend fun searchLibrary(
        query: String,
        limit: Int,
        offset: Int,
    ): SearchContent = searchRemoteDataSource
        .getSearchResults(query, limit, offset)
        .toModel(baseUrl)

    override suspend fun searchTracks(
        query: String,
        limit: Int,
        offset: Int,
    ): PageModel<TrackModel> = searchRemoteDataSource
        .getTracksSearchResults(query, limit, offset)
        .pageToModel { it.toModel(baseUrl) }
}