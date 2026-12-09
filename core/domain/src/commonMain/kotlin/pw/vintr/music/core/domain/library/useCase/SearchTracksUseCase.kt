package pw.vintr.music.core.domain.library.useCase

import pw.vintr.music.core.domain.library.model.track.TrackModel
import pw.vintr.music.core.domain.library.repository.SearchRepository
import pw.vintr.music.core.domain.pagination.model.PageModel

class SearchTracksUseCase(
    private val searchRepository: SearchRepository,
) {
    suspend fun invoke(
        query: String,
        limit: Int,
        offset: Int,
    ): PageModel<TrackModel> = searchRepository.searchTracks(query, limit, offset)
}