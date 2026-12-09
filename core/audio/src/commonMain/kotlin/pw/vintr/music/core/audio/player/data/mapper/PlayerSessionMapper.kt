package pw.vintr.music.core.audio.player.data.mapper

import pw.vintr.music.core.audio.player.domain.model.session.PlayerSessionModel
import pw.vintr.music.core.data.library.mapper.artistModel
import pw.vintr.music.core.data.library.mapper.toCacheObject
import pw.vintr.music.core.data.library.mapper.toModel
import pw.vintr.music.core.data.library.media.MediaServerBaseUrlProvider
import pw.vintr.music.core.database.cacheDomain.player.entity.PlayerSessionCacheObject

fun PlayerSessionModel.toCacheObject(): PlayerSessionCacheObject = when (this) {
    is PlayerSessionModel.Empty -> PlayerSessionCacheObject(
        album = null,
        artist = null,
        tracks = emptyList(),
    )
    is PlayerSessionModel.Album -> PlayerSessionCacheObject(
        album = album.toCacheObject(),
        tracks = tracks.map { it.toCacheObject() },
    )
    is PlayerSessionModel.Artist -> PlayerSessionCacheObject(
        artist = artist.name,
        sessionId = sessionId,
        totalCount = totalCount,
        tracks = tracks.map { it.toCacheObject() },
    )
    is PlayerSessionModel.Playlist -> PlayerSessionCacheObject(
        playlistId = playlistId,
        tracks = tracks.map { it.toCacheObject() },
    )
    is PlayerSessionModel.Flow -> PlayerSessionCacheObject(
        sessionId = sessionId,
        totalCount = totalCount,
        tracks = tracks.map { it.toCacheObject() },
    )
    is PlayerSessionModel.Custom -> PlayerSessionCacheObject(
        tracks = tracks.map { it.toCacheObject() },
    )
    is PlayerSessionModel.Paged -> error("Unhandled paged session type: $this")
}

fun PlayerSessionCacheObject.toModel(
    baseUrlProvider: MediaServerBaseUrlProvider,
): PlayerSessionModel {
    val tracks = tracks.map { it.toModel(baseUrlProvider) }
    val album = album
    val artist = artist
    val playlistId = playlistId
    val sessionId = sessionId
    val totalCount = totalCount

    return when {
        album != null -> {
            PlayerSessionModel.Album(
                album = album.toModel(baseUrlProvider),
                tracks = tracks,
            )
        }
        artist != null &&
            sessionId != null &&
            totalCount != null -> {
            PlayerSessionModel.Artist(
                artist = artistModel(artist, baseUrlProvider.get()),
                sessionId = sessionId,
                totalCount = totalCount,
                tracks = tracks,
            )
        }
        playlistId != null -> {
            PlayerSessionModel.Playlist(
                playlistId = playlistId,
                tracks = tracks,
            )
        }
        sessionId != null && totalCount != null -> {
            PlayerSessionModel.Flow(
                sessionId = sessionId,
                totalCount = totalCount,
                tracks = tracks,
            )
        }
        tracks.isNotEmpty() -> {
            PlayerSessionModel.Custom(
                tracks = tracks,
            )
        }
        else -> {
            PlayerSessionModel.Empty
        }
    }
}