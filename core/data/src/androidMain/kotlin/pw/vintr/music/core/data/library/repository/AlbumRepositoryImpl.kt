package pw.vintr.music.core.data.library.repository

import pw.vintr.music.core.data.library.mapper.toModel
import pw.vintr.music.core.data.library.media.MediaServerBaseUrlProvider
import pw.vintr.music.core.data.library.source.AlbumRemoteDataSource
import pw.vintr.music.core.domain.library.model.album.AlbumModel
import pw.vintr.music.core.domain.library.repository.AlbumRepository

internal class AlbumRepositoryImpl(
    private val albumRemoteDataSource: AlbumRemoteDataSource,
    private val baseUrlProvider: MediaServerBaseUrlProvider,
) : AlbumRepository {

    override suspend fun getAlbumsByArtist(artist: String): List<AlbumModel> =
        albumRemoteDataSource.getAlbumsByArtist(artist)
            .map { it.toModel(baseUrlProvider.get()) }
}