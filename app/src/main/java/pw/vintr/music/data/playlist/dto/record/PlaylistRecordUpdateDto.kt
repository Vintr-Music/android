package pw.vintr.music.data.playlist.dto.record

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PlaylistRecordUpdateDto(
    @SerialName("trackId")
    val trackId: String,
    @SerialName("ordinal")
    val ordinal: Int,
)
