package pw.vintr.music.core.domain.library.useCase

import pw.vintr.music.core.domain.library.config.LibraryConfig.TRACKS_PAGE_SIZE
import pw.vintr.music.core.domain.library.model.track.TrackModel
import pw.vintr.music.core.domain.library.repository.TrackRepository
import pw.vintr.music.core.domain.pagination.model.PageModel

class GetShuffledTracksPageUseCase(
    private val trackRepository: TrackRepository,
) {
    suspend operator fun invoke(
        sessionId: String,
        limit: Int = TRACKS_PAGE_SIZE,
        offset: Int = 0,
        artist: String? = null,
    ): PageModel<TrackModel> = trackRepository.getShuffledTracksPage(
        sessionId = sessionId,
        limit = limit,
        offset = offset,
        artist = artist,
    )
}
