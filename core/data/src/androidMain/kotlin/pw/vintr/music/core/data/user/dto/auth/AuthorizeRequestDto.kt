package pw.vintr.music.core.data.user.dto.auth

import com.google.gson.annotations.SerializedName

internal data class AuthorizeRequestDto(
    @SerializedName("login")
    val login: String,
    @SerializedName("password")
    val password: String,
)
