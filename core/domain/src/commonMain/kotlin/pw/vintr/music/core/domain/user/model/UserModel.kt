package pw.vintr.music.core.domain.user.model

data class UserModel(
    val id: String,
    val login: String,
    val firstName: String,
    val lastName: String,
) {
    val fullName = "$firstName $lastName"
}
