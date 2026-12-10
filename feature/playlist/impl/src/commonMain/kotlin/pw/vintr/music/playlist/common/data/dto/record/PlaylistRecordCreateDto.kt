package pw.vintr.music.playlist.common.data.dto.record

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PlaylistRecordCreateDto(
    @SerialName("playlistId")
    val playlistId: String,
    @SerialName("trackId")
    val trackId: String,
)
