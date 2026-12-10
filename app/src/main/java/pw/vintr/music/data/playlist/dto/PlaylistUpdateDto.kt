package pw.vintr.music.data.playlist.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PlaylistUpdateDto(
    @SerialName("playlistId")
    val id: String,
    @SerialName("name")
    val name: String,
    @SerialName("description")
    val description: String,
)
