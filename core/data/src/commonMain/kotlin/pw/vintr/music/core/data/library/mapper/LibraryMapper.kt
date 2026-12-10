package pw.vintr.music.core.data.library.mapper

import pw.vintr.music.core.data.library.dto.album.AlbumDto
import pw.vintr.music.core.data.library.dto.search.SearchContentDto
import pw.vintr.music.core.data.library.dto.track.TrackDto
import pw.vintr.music.core.data.library.dto.track.TrackFormatDto
import pw.vintr.music.core.data.library.dto.track.TrackMetadataDto
import pw.vintr.music.core.tools.http.MediaUrlBuilder
import pw.vintr.music.core.domain.library.model.album.AlbumModel
import pw.vintr.music.core.domain.library.model.artist.ArtistModel
import pw.vintr.music.core.domain.library.model.search.SearchContent
import pw.vintr.music.core.domain.library.model.track.TrackFormatModel
import pw.vintr.music.core.domain.library.model.track.TrackMetadataModel
import pw.vintr.music.core.domain.library.model.track.TrackModel

fun AlbumDto.toModel(baseUrl: String): AlbumModel {
    val artistModel = artistModel(artist, baseUrl)
    return AlbumModel(
        artist = artistModel,
        name = name.orEmpty(),
        year = year,
        artworkUrl = MediaUrlBuilder.artworkForAlbum(baseUrl, artistModel.name, name.orEmpty()),
    )
}

fun AlbumModel.toDto() = AlbumDto(
    artist = artist.name,
    name = name,
    year = year,
)

fun TrackFormatDto.toModel() = TrackFormatModel(
    bitrate = bitrate,
    codec = codec.orEmpty(),
    codecProfile = codecProfile.orEmpty(),
    container = container.orEmpty(),
    duration = duration,
    lossless = lossless,
    numberOfChannels = numberOfChannels,
    sampleRate = sampleRate,
    tagTypes = tagTypes.orEmpty(),
    tool = tool.orEmpty(),
)

fun TrackMetadataDto.toModel(baseUrl: String): TrackMetadataModel {
    val artistModels = artists?.map { artistModel(it, baseUrl) }.orEmpty()
    val primaryArtist = artistModels.firstOrNull() ?: artistModel("", baseUrl)
    val albumName = album.orEmpty()
    return TrackMetadataModel(
        album = albumName,
        artists = artistModels,
        genre = genre.orEmpty(),
        title = title.orEmpty(),
        number = track.no ?: 0,
        year = year,
        albumModel = AlbumModel(
            artist = primaryArtist,
            name = albumName,
            year = year,
            artworkUrl = MediaUrlBuilder.artworkForAlbum(baseUrl, primaryArtist.name, albumName),
        ),
    )
}

fun TrackDto.toModel(baseUrl: String): TrackModel = TrackModel(
    filePath = filePath,
    format = format.toModel(),
    md5 = md5,
    metadata = metadata.toModel(baseUrl),
    playerUrl = MediaUrlBuilder.player(baseUrl, filePath),
    artworkUrl = MediaUrlBuilder.artworkForTrack(baseUrl, filePath),
)

fun SearchContentDto.toModel(baseUrl: String) = SearchContent(
    artists = artists.map { artistModel(it, baseUrl) },
    albums = albums.map { it.toModel(baseUrl) },
    tracks = tracks.map { it.toModel(baseUrl) },
)