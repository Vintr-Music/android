package pw.vintr.music.core.domain.user.useCase

import pw.vintr.music.core.domain.user.model.UserModel
import pw.vintr.music.core.domain.user.repository.UserRepository

class AuthorizeUseCase(
    private val userRepository: UserRepository
) {

    suspend operator fun invoke(login: String, password: String): UserModel {
        val authResponse = userRepository.authorize(login, password)

        userRepository.setAccessToken(authResponse.token)
        userRepository.setUserId(authResponse.user.id)

        return authResponse.user
    }
}
