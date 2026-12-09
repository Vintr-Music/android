package pw.vintr.music.core.domain.library.useCase

import pw.vintr.music.core.domain.library.model.track.TrackModel
import pw.vintr.music.core.domain.library.repository.TrackRepository

class GetAlbumTracksUseCase(
    private val trackRepository: TrackRepository,
) {
    suspend operator fun invoke(
        artist: String,
        album: String,
    ): List<TrackModel> = trackRepository.getTracksByAlbum(artist, album)
}