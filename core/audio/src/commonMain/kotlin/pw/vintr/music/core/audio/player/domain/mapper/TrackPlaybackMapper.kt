package pw.vintr.music.core.audio.player.domain.mapper

import pw.vintr.music.core.audio.player.domain.controller.PlaybackMediaItem
import pw.vintr.music.core.domain.library.model.track.TrackModel

fun TrackModel.toPlaybackMediaItem() = PlaybackMediaItem(
    mediaId = md5,
    uri = playerUrl,
    title = metadata.title,
    artist = metadata.artist,
    album = metadata.album,
    artworkUri = artworkUrl,
)