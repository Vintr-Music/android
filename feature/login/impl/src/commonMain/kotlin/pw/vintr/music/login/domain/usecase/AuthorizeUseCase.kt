package pw.vintr.music.login.domain.usecase

import pw.vintr.music.core.domain.user.model.UserModel
import pw.vintr.music.core.domain.user.repository.UserRepository

internal class AuthorizeUseCase(
    private val userRepository: UserRepository,
) {

    suspend operator fun invoke(login: String, password: String): UserModel {
        val authResponse = userRepository.authorize(login, password)

        userRepository.setAccessToken(authResponse.token)
        userRepository.setUserId(authResponse.user.id)

        return authResponse.user
    }
}
