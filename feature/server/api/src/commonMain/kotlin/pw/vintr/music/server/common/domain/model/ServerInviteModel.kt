package pw.vintr.music.server.common.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class ServerInviteModel(
    val id: String,
    val server: ServerModel,
    val code: Int,
    val isUnlimited: Boolean,
    val expiry: Long?,
)