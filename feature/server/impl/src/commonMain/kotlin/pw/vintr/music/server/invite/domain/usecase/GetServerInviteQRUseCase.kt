package pw.vintr.music.server.invite.domain.usecase

import androidx.compose.ui.graphics.ImageBitmap
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import pw.vintr.music.server.common.data.dto.ConnectNewServerRequestDto
import pw.vintr.music.server.common.domain.model.ServerInviteModel
import pw.vintr.music.server.invite.domain.qr.generateQrImageBitmap

internal class GetServerInviteQRUseCase {

    operator fun invoke(
        inviteModel: ServerInviteModel,
        widthPx: Int,
        heightPx: Int,
    ): ImageBitmap {
        val inviteJson = Json.encodeToString(
            ConnectNewServerRequestDto(
                serverName = inviteModel.server.name,
                code = inviteModel.code.toString(),
            ),
        )
        return generateQrImageBitmap(
            data = inviteJson,
            widthPx = widthPx,
            heightPx = heightPx,
        )
    }
}
