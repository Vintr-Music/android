package pw.vintr.music.server.common.domain.usecase.selection

import pw.vintr.music.server.common.data.repository.ServerRepository

class GetIsServerSelectedUseCase internal constructor(
    private val serverRepository: ServerRepository,
) {
    operator fun invoke() = serverRepository.getSelectedServerId().isNullOrBlank().not()
}