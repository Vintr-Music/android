package pw.vintr.music.register.domain.usecase

import pw.vintr.music.core.domain.user.model.UserModel
import pw.vintr.music.core.domain.user.repository.UserRepository

internal class RegisterUseCase(
    private val userRepository: UserRepository,
) {

    suspend operator fun invoke(
        login: String,
        password: String,
        firstName: String,
        lastName: String,
    ): UserModel {
        val authResponse = userRepository.register(login, password, firstName, lastName)

        userRepository.setAccessToken(authResponse.token)
        userRepository.setUserId(authResponse.user.id)

        return authResponse.user
    }
}
