package pw.vintr.music.core.domain.user.useCase

import pw.vintr.music.core.domain.user.model.UserModel
import pw.vintr.music.core.domain.user.repository.UserRepository

class GetProfileUseCase(
    private val userRepository: UserRepository
) {

    suspend operator fun invoke(): UserModel = userRepository
        .getProfile()
        .also { userRepository.setUserId(it.id) }
}
