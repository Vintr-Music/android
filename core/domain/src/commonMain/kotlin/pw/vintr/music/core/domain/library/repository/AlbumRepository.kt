package pw.vintr.music.core.domain.library.repository

import pw.vintr.music.core.domain.library.model.album.AlbumModel

interface AlbumRepository {
    suspend fun getAlbumsByArtist(artist: String): List<AlbumModel>
}