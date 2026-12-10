package pw.vintr.music.core.data.user.repository

import pw.vintr.music.core.data.user.dto.auth.AuthorizeRequestDto
import pw.vintr.music.core.data.user.dto.register.RegisterRequestDto
import pw.vintr.music.core.data.user.mapper.toModel
import pw.vintr.music.core.data.user.source.UserPreferencesDataSource
import pw.vintr.music.core.data.user.source.UserRemoteDataSource
import pw.vintr.music.core.domain.user.model.AuthorizeModel
import pw.vintr.music.core.domain.user.model.UserModel
import pw.vintr.music.core.domain.user.repository.UserRepository

internal class UserRepositoryImpl(
    private val remoteDataSource: UserRemoteDataSource,
    private val preferencesDataSource: UserPreferencesDataSource
) : UserRepository {

    override suspend fun authorize(login: String, password: String): AuthorizeModel {
        val response = remoteDataSource.authorize(AuthorizeRequestDto(login, password))
        return AuthorizeModel(
            user = response.user.toModel(),
            token = response.token,
        )
    }

    override suspend fun register(
        login: String,
        password: String,
        firstName: String,
        lastName: String,
    ): AuthorizeModel {
        val response = remoteDataSource.register(
            RegisterRequestDto(login, password, firstName, lastName)
        )
        return AuthorizeModel(
            user = response.user.toModel(),
            token = response.token,
        )
    }

    override fun setAccessToken(token: String) = preferencesDataSource.setAccessToken(token)

    override fun getAccessToken() = preferencesDataSource.getAccessToken()

    override fun removeAccessToken() = preferencesDataSource.removeAccessToken()

    override fun setUserId(userId: String) = preferencesDataSource.setUserId(userId)

    override fun getUserId() = preferencesDataSource.getUserId()

    override fun removeUserId() = preferencesDataSource.removeUserId()

    override suspend fun getProfile(): UserModel = remoteDataSource.getProfile().toModel()
}
