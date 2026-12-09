package pw.vintr.music.core.domain.library.useCase

import pw.vintr.music.core.domain.library.model.artist.ArtistModel
import pw.vintr.music.core.domain.library.repository.ArtistRepository

class GetArtistListUseCase(
    private val artistRepository: ArtistRepository,
) {
    suspend operator fun invoke(): List<ArtistModel> = artistRepository.getArtistList()
}