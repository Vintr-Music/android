package pw.vintr.music.data.playlist.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import pw.vintr.music.data.playlist.dto.record.PlaylistRecordUpdateDto

@Serializable
data class PlaylistUpdateRecordsDto(
    @SerialName("playlistId")
    val playlistId: String,
    @SerialName("updateData")
    val updateData: List<PlaylistRecordUpdateDto> = emptyList(),
)
