package pw.vintr.music.core.domain.user.useCase

import pw.vintr.music.core.domain.user.repository.UserRepository

class LogoutUseCase(
    private val userRepository: UserRepository,
    private val clearSelectedServerId: () -> Unit,
) {

    operator fun invoke() {
        userRepository.removeAccessToken()
        userRepository.removeUserId()
        clearSelectedServerId()
    }
}
