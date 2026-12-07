package pw.vintr.music.core.data.user.dto.auth

import com.google.gson.annotations.SerializedName
import pw.vintr.music.core.data.user.dto.UserDto

internal data class AuthorizeResponseDto(
    @SerializedName("user")
    val user: UserDto,
    @SerializedName("token")
    val token: String
)
