package pw.vintr.music.core.domain.library.repository

import pw.vintr.music.core.domain.library.model.artist.ArtistModel

interface ArtistRepository {
    suspend fun getArtistList(): List<ArtistModel>
}