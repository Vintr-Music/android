package pw.vintr.music.playlist.common.data.dto.record

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PlaylistRecordUpdateDto(
    @SerialName("trackId")
    val trackId: String,
    @SerialName("ordinal")
    val ordinal: Int,
)
