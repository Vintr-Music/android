package pw.vintr.music.core.data.library.mapper

import pw.vintr.music.core.data.library.media.MediaServerBaseUrlProvider
import pw.vintr.music.core.tools.http.MediaUrlBuilder
import pw.vintr.music.core.database.cacheDomain.player.entity.AlbumCacheObject
import pw.vintr.music.core.domain.library.model.album.AlbumModel

fun AlbumModel.toCacheObject() = AlbumCacheObject(
    artist = artist.name,
    name = name,
    year = year,
)

fun AlbumCacheObject.toModel(baseUrlProvider: MediaServerBaseUrlProvider): AlbumModel {
    val baseUrl = baseUrlProvider.get()
    val artist = artistModel(artist, baseUrl)
    return AlbumModel(
        artist = artist,
        name = name.orEmpty(),
        year = year,
        artworkUrl = MediaUrlBuilder.artworkForAlbum(
            baseUrl,
            artist.name,
            name.orEmpty(),
        ),
    )
}
