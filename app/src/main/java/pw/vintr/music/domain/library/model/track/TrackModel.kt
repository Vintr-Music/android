package pw.vintr.music.domain.library.model.track

import android.net.Uri
import android.os.Parcelable
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import kotlinx.parcelize.IgnoredOnParcel
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable
import pw.vintr.music.data.library.dto.track.TrackDto
import pw.vintr.music.tools.http.MediaUrlBuilder

@Serializable
@Parcelize
data class TrackModel(
    val filePath: String,
    val md5: String,
    val format: TrackFormatModel,
    val metadata: TrackMetadataModel,
) : Parcelable {

    @IgnoredOnParcel
    val playerUrl = MediaUrlBuilder.player(filePath)

    @IgnoredOnParcel
    val artworkUrl = MediaUrlBuilder.artworkForTrack(filePath)
}

fun TrackDto.toModel() = TrackModel(
    filePath = filePath,
    format = format.toModel(),
    md5 = md5,
    metadata = metadata.toModel(),
)

fun TrackModel.toMediaItem() = MediaItem.Builder()
    .setUri(playerUrl)
    .setMediaId(md5)
    .setMediaMetadata(
        MediaMetadata.Builder()
            .setArtist(metadata.artist)
            .setTitle(metadata.title)
            .setAlbumTitle(metadata.album)
            .setArtworkUri(
                runCatching { Uri.parse(artworkUrl) }
                    .getOrNull()
            )
            .build()
    )
    .build()
