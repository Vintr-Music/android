package pw.vintr.music.core.domain.library.useCase

import pw.vintr.music.core.domain.library.model.album.AlbumModel
import pw.vintr.music.core.domain.library.repository.AlbumRepository

class GetArtistAlbumsUseCase(
    private val albumRepository: AlbumRepository,
) {
    suspend operator fun invoke(artist: String): List<AlbumModel> =
        albumRepository.getAlbumsByArtist(artist)
}