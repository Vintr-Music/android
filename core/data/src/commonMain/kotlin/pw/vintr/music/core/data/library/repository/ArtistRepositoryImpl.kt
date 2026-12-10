package pw.vintr.music.core.data.library.repository

import pw.vintr.music.core.data.library.mapper.artistModel
import pw.vintr.music.core.data.library.media.MediaServerBaseUrlProvider
import pw.vintr.music.core.data.library.source.ArtistRemoteDataSource
import pw.vintr.music.core.domain.library.model.artist.ArtistModel
import pw.vintr.music.core.domain.library.repository.ArtistRepository

internal class ArtistRepositoryImpl(
    private val remoteDataSource: ArtistRemoteDataSource,
    private val baseUrlProvider: MediaServerBaseUrlProvider,
) : ArtistRepository {

    override suspend fun getArtistList(): List<ArtistModel> {
        val baseUrl = baseUrlProvider.get()
        return remoteDataSource.getArtistList()
            .map { artistModel(it, baseUrl) }
    }
}