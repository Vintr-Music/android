package pw.vintr.music.core.data.user.dto.register

import com.google.gson.annotations.SerializedName

internal data class RegisterRequestDto(
    @SerializedName("login")
    val login: String,
    @SerializedName("password")
    val password: String,
    @SerializedName("firstName")
    val firstName: String,
    @SerializedName("lastName")
    val lastName: String,
)
