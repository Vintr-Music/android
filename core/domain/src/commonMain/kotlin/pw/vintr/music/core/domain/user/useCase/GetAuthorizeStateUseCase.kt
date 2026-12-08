package pw.vintr.music.core.domain.user.useCase

import pw.vintr.music.core.domain.user.repository.UserRepository

class GetAuthorizeStateUseCase(private val userRepository: UserRepository) {
    operator fun invoke() = !userRepository.getAccessToken().isNullOrBlank()
}
