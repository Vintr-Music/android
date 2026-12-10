package pw.vintr.music.server.common.domain.usecase.selection

import pw.vintr.music.server.common.data.repository.ServerRepository
import pw.vintr.music.server.common.domain.model.ServerModel

internal class SelectServerUseCase(
    private val serverRepository: ServerRepository,
) {

    operator fun invoke(server: ServerModel) {
        serverRepository.setSelectedServerId(server.id)
    }
}