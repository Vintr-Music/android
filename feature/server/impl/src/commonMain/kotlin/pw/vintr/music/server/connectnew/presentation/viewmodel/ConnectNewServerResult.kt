package pw.vintr.music.server.connectnew.presentation.viewmodel

import pw.vintr.music.server.common.domain.model.ServerModel

internal data class ConnectNewServerResult(
    val connectedServer: ServerModel,
) {
    companion object {
        const val KEY = "connect-new-server-result"
    }
}