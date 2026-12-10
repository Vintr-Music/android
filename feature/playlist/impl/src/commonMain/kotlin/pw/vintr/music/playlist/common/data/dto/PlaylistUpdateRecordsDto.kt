package pw.vintr.music.playlist.common.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import pw.vintr.music.playlist.common.data.dto.record.PlaylistRecordUpdateDto

@Serializable
internal data class PlaylistUpdateRecordsDto(
    @SerialName("playlistId")
    val playlistId: String,
    @SerialName("updateData")
    val updateData: List<PlaylistRecordUpdateDto> = emptyList(),
)
