package pw.vintr.music.playlist.common.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PlaylistCreateDto(
    @SerialName("name")
    val name: String,
    @SerialName("description")
    val description: String,
)
