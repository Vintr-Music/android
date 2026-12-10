package pw.vintr.music.server.invite.presentation.viewmodel

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import pw.vintr.music.core.presentation.base.BaseScreenState
import pw.vintr.music.core.presentation.base.BaseViewModel
import pw.vintr.music.server.common.domain.model.ServerInviteModel
import pw.vintr.music.server.common.domain.usecase.accesscontrol.GetServerInviteListUseCase
import pw.vintr.music.server.invite.presentation.navigation.ServerInviteDetailsNavigationScreen

internal class ServerInviteListViewModel(
    private val serverId: String,
    private val getServerInviteListUseCase: GetServerInviteListUseCase,
) : BaseViewModel() {

    private val _screenState = MutableStateFlow<BaseScreenState<List<ServerInviteModel>>>(
        value = BaseScreenState.Loading(),
    )
    val screenState = _screenState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        _screenState.loadWithStateHandling { getServerInviteListUseCase.invoke(serverId) }
    }

    fun refreshData() {
        _screenState.refreshWithStateHandling { getServerInviteListUseCase.invoke(serverId) }
    }

    fun openInviteDetails(inviteModel: ServerInviteModel) {
        navigator.forward(ServerInviteDetailsNavigationScreen(inviteModel))
    }
}