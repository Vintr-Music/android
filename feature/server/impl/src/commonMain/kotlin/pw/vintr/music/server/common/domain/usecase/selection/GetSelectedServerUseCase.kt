package pw.vintr.music.server.common.domain.usecase.selection

import pw.vintr.music.core.domain.user.repository.UserRepository
import pw.vintr.music.server.common.data.repository.ServerRepository
import pw.vintr.music.server.common.domain.exception.ServerNotSelectedException
import pw.vintr.music.server.common.domain.model.ServerModel
import pw.vintr.music.server.common.domain.model.toModel

class GetSelectedServerUseCase internal constructor(
    private val serverRepository: ServerRepository,
    private val userRepository: UserRepository,
) {

    suspend operator fun invoke(): ServerModel {
        val currentUserId = userRepository.getUserId()
        val serverDto = serverRepository.getSelectedServerId()
            ?.let { serverRepository.getServerById(it) }

        return serverDto?.toModel(
            haveAccessControl = serverDto.owner == currentUserId,
        ) ?: throw ServerNotSelectedException
    }
}