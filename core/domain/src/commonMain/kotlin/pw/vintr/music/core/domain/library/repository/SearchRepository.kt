package pw.vintr.music.core.domain.library.repository

import pw.vintr.music.core.domain.library.model.search.SearchContent
import pw.vintr.music.core.domain.library.model.track.TrackModel
import pw.vintr.music.core.domain.pagination.model.PageModel

interface SearchRepository {
    suspend fun searchLibrary(
        query: String,
        limit: Int,
        offset: Int,
    ): SearchContent

    suspend fun searchTracks(
        query: String,
        limit: Int,
        offset: Int,
    ): PageModel<TrackModel>
}