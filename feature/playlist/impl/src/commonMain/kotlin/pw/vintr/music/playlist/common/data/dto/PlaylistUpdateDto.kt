package pw.vintr.music.playlist.common.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class PlaylistUpdateDto(
    @SerialName("playlistId")
    val id: String,
    @SerialName("name")
    val name: String,
    @SerialName("description")
    val description: String,
)
