package pw.vintr.music.core.audio.player.domain.controller

data class PlaybackMediaItem(
    val mediaId: String,
    val uri: String,
    val title: String,
    val artist: String,
    val album: String,
    val artworkUri: String?,
)