package pw.vintr.music.data.library.mapper

import pw.vintr.music.core.database.cacheDomain.player.entity.AlbumCacheObject
import pw.vintr.music.domain.library.model.album.AlbumModel
import pw.vintr.music.domain.library.model.artist.ArtistModel

fun AlbumModel.toCacheObject() = AlbumCacheObject(
    artist = artist.name,
    name = name,
    year = year,
)

fun AlbumCacheObject.toModel() = AlbumModel(
    artist = ArtistModel(artist),
    name = name.orEmpty(),
    year = year,
)
