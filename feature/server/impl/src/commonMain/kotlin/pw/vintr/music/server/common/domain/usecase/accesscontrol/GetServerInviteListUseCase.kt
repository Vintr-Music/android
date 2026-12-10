package pw.vintr.music.server.common.domain.usecase.accesscontrol

import pw.vintr.music.server.common.data.repository.ServerRepository
import pw.vintr.music.server.common.domain.model.ServerInviteModel
import pw.vintr.music.server.common.domain.model.toModel

internal class GetServerInviteListUseCase(private val serverRepository: ServerRepository) {

    suspend operator fun invoke(serverId: String): List<ServerInviteModel> {
        return serverRepository.getServerInvites(serverId).map { it.toModel() }
    }
}