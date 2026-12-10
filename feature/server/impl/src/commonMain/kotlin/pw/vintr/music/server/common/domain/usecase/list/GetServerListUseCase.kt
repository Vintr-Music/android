package pw.vintr.music.server.common.domain.usecase.list

import pw.vintr.music.core.domain.user.repository.UserRepository
import pw.vintr.music.server.common.data.repository.ServerRepository
import pw.vintr.music.server.common.domain.model.ServerModel
import pw.vintr.music.server.common.domain.model.toModel

internal class GetServerListUseCase(
    private val serverRepository: ServerRepository,
    private val userRepository: UserRepository,
) {

    suspend operator fun invoke(): List<ServerModel> {
        val currentUserId = userRepository.getUserId()

        return serverRepository
            .getServerList()
            .map { it.toModel(haveAccessControl = it.owner == currentUserId) }
    }
}