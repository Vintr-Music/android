package pw.vintr.music.server.invite.presentation.viewmodel

import androidx.compose.ui.graphics.ImageBitmap
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pw.vintr.music.core.presentation.base.BaseViewModel
import pw.vintr.music.server.common.domain.model.ServerInviteModel
import pw.vintr.music.server.invite.domain.usecase.GetServerInviteQRUseCase

internal class ServerInviteDetailsViewModel(
    private val invite: ServerInviteModel,
    private val getServerInviteQRUseCase: GetServerInviteQRUseCase,
) : BaseViewModel() {

    private val _screenState = MutableStateFlow(ServerInviteDetailsState(invite))
    val screenState = _screenState.asStateFlow()

    fun loadQR(widthPx: Int, heightPx: Int) {
        launch(createExceptionHandler()) {
            _screenState.update {
                it.copy(
                    qrImage = getServerInviteQRUseCase.invoke(
                        inviteModel = invite,
                        widthPx = widthPx,
                        heightPx = heightPx,
                    ),
                )
            }
        }
    }
}

internal data class ServerInviteDetailsState(
    val invite: ServerInviteModel,
    val qrImage: ImageBitmap? = null,
)
