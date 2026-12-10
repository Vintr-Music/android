package pw.vintr.music.core.data.library.dto.album

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AlbumDto(
    @SerialName("artist")
    val artist: String,
    @SerialName("name")
    val name: String? = null,
    @SerialName("year")
    val year: Int? = null,
)
