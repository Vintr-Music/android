package pw.vintr.music.core.data.user.dto.auth

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class AuthorizeRequestDto(
    @SerialName("login")
    val login: String,
    @SerialName("password")
    val password: String,
)
