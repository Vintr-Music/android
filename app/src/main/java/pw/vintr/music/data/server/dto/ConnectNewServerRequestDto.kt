package pw.vintr.music.data.server.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ConnectNewServerRequestDto(
    @SerialName("serverName")
    val serverName: String,
    @SerialName("code")
    val code: String,
)
