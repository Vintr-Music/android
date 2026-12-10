package pw.vintr.music.playlist.common.data.dto.record

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import pw.vintr.music.core.data.library.dto.track.TrackDto

@Serializable
internal data class PlaylistRecordDto(
    @SerialName("id")
    val id: String,
    @SerialName("playlistId")
    val playlistId: String,
    @SerialName("ordinal")
    val ordinal: Int,
    @SerialName("track")
    val track: TrackDto,
)
