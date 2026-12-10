package pw.vintr.music.server.common.domain.usecase.connectnew

import kotlinx.serialization.json.Json
import pw.vintr.music.server.common.data.dto.ConnectNewServerRequestDto
import pw.vintr.music.server.common.data.repository.ServerRepository
import pw.vintr.music.server.common.domain.model.ServerModel
import pw.vintr.music.server.common.domain.model.toModel

internal class ConnectNewServerUseCase(
    private val serverRepository: ServerRepository,
) {

    suspend operator fun invoke(serverName: String, inviteCode: String): ServerModel {
        return serverRepository
            .connectNewServer(
                ConnectNewServerRequestDto(
                    serverName = serverName,
                    code = inviteCode,
                ),
            )
            .toModel()
    }

    suspend operator fun invoke(qrData: String): ServerModel {
        val decodedData = Json.decodeFromString<ConnectNewServerRequestDto>(qrData)

        return serverRepository.connectNewServer(decodedData).toModel()
    }
}