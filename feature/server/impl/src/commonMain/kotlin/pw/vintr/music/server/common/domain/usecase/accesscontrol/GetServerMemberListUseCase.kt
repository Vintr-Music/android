package pw.vintr.music.server.common.domain.usecase.accesscontrol

import pw.vintr.music.core.data.user.mapper.toModel
import pw.vintr.music.core.domain.user.model.UserModel
import pw.vintr.music.server.common.data.repository.ServerRepository

internal class GetServerMemberListUseCase(private val serverRepository: ServerRepository) {

    suspend operator fun invoke(serverId: String): List<UserModel> {
        return serverRepository.getServerMembers(serverId).map { it.toModel() }
    }
}