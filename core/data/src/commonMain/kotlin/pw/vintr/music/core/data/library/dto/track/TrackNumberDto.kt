package pw.vintr.music.core.data.library.dto.track

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TrackNumberDto(
    @SerialName("no")
    val no: Int? = null,
    @SerialName("of")
    val of: Int? = null,
)
