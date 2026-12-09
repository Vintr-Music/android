package pw.vintr.music.core.audio.player.data.mapper

import android.net.Uri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import pw.vintr.music.core.audio.player.domain.controller.PlaybackMediaItem

fun PlaybackMediaItem.toMediaItem() = MediaItem.Builder()
    .setUri(uri)
    .setMediaId(mediaId)
    .setMediaMetadata(
        MediaMetadata.Builder()
            .setArtist(artist)
            .setTitle(title)
            .setAlbumTitle(album)
            .setArtworkUri(
                artworkUri?.let { runCatching { Uri.parse(it) }.getOrNull() },
            )
            .build(),
    )
    .build()

fun List<PlaybackMediaItem>.toMediaItems() = map { it.toMediaItem() }