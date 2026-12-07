package pw.vintr.music.core.domain.user.model

data class AuthorizeModel(
    val user: UserModel,
    val token: String,
)
