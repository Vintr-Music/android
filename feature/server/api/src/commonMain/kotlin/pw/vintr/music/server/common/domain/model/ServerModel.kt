package pw.vintr.music.server.common.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class ServerModel(
    val id: String,
    val name: String,
    val owner: String,
    val users: List<String>,
    val haveAccessControl: Boolean,
)