package pw.vintr.music.core.data.library.mapper

import pw.vintr.music.core.tools.http.MediaUrlBuilder
import pw.vintr.music.core.domain.library.model.artist.ArtistModel

fun artistModel(name: String, baseUrl: String): ArtistModel = ArtistModel(
    name = name,
    artworkUrl = MediaUrlBuilder.artworkForArtist(baseUrl, name),
)
