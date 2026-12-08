package pw.vintr.music.core.domain.user.repository

import pw.vintr.music.core.domain.user.model.AuthorizeModel
import pw.vintr.music.core.domain.user.model.UserModel

interface UserRepository {

    suspend fun authorize(login: String, password: String): AuthorizeModel

    suspend fun register(
        login: String,
        password: String,
        firstName: String,
        lastName: String,
    ): AuthorizeModel

    fun setAccessToken(token: String)

    fun getAccessToken(): String?

    fun removeAccessToken()

    fun setUserId(userId: String)

    fun getUserId(): String?

    fun removeUserId()

    suspend fun getProfile(): UserModel
}
