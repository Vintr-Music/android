package pw.vintr.music.core.data.user.dto.auth

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import pw.vintr.music.core.data.user.dto.UserDto

@Serializable
internal data class AuthorizeResponseDto(
    @SerialName("user")
    val user: UserDto,
    @SerialName("token")
    val token: String,
)
