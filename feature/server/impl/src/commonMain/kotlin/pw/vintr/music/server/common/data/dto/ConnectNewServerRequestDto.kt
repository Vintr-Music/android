package pw.vintr.music.server.common.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class ConnectNewServerRequestDto(
    @SerialName("serverName")
    val serverName: String,
    @SerialName("code")
    val code: String,
)