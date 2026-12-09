package pw.vintr.music.core.data.library.mapper

import pw.vintr.music.core.data.library.media.MediaServerBaseUrlProvider
import pw.vintr.music.core.tools.http.MediaUrlBuilder
import pw.vintr.music.core.database.cacheDomain.player.entity.TrackCacheObject
import pw.vintr.music.core.domain.library.model.album.AlbumModel
import pw.vintr.music.core.domain.library.model.track.TrackFormatModel
import pw.vintr.music.core.domain.library.model.track.TrackMetadataModel
import pw.vintr.music.core.domain.library.model.track.TrackModel

fun TrackModel.toCacheObject() = TrackCacheObject(
    md5 = md5,
    filePath = filePath,
    bitrate = format.bitrate,
    codec = format.codec,
    codecProfile = format.codecProfile,
    container = format.container,
    duration = format.duration,
    lossless = format.lossless,
    numberOfChannels = format.numberOfChannels,
    sampleRate = format.sampleRate,
    tagTypes = format.tagTypes,
    tool = format.tool,
    album = metadata.album,
    artists = metadata.artists.map { it.name },
    genre = metadata.genre,
    title = metadata.title,
    number = metadata.number,
    year = metadata.year,
)

fun TrackCacheObject.toModel(baseUrlProvider: MediaServerBaseUrlProvider): TrackModel {
    val baseUrl = baseUrlProvider.get()
    val primaryArtist = artistModel(artists.firstOrNull().orEmpty(), baseUrl)
    val albumName = album.orEmpty()
    return TrackModel(
        filePath = filePath,
        md5 = md5,
        format = TrackFormatModel(
            bitrate = bitrate,
            codec = codec.orEmpty(),
            codecProfile = codecProfile.orEmpty(),
            container = container.orEmpty(),
            duration = duration,
            lossless = lossless,
            numberOfChannels = numberOfChannels,
            sampleRate = sampleRate,
            tagTypes = tagTypes,
            tool = tool.orEmpty(),
        ),
        metadata = TrackMetadataModel(
            album = albumName,
            artists = artists.map { artistModel(it, baseUrl) },
            genre = genre,
            title = title.orEmpty(),
            number = number ?: 0,
            year = year,
            albumModel = AlbumModel(
                artist = primaryArtist,
                name = albumName,
                year = year,
                artworkUrl = MediaUrlBuilder.artworkForAlbum(baseUrl, primaryArtist.name, albumName),
            ),
        ),
        playerUrl = MediaUrlBuilder.player(baseUrl, filePath),
        artworkUrl = MediaUrlBuilder.artworkForTrack(baseUrl, filePath),
    )
}
