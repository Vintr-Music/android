package pw.vintr.music.server.common.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class ServerInviteDto(
    @SerialName("_id")
    val id: String,
    @SerialName("server")
    val server: ServerDto,
    @SerialName("code")
    val code: Int,
    @SerialName("isUnlimited")
    val isUnlimited: Boolean,
    @SerialName("expiry")
    val expiry: String? = null,
)