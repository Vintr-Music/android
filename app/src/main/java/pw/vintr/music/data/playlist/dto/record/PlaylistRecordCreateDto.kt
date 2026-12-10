package pw.vintr.music.data.playlist.dto.record

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PlaylistRecordCreateDto(
    @SerialName("playlistId")
    val playlistId: String,
    @SerialName("trackId")
    val trackId: String,
)
