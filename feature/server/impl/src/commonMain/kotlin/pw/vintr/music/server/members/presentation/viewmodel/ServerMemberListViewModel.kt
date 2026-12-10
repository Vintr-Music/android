package pw.vintr.music.server.members.presentation.viewmodel

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import pw.vintr.music.core.domain.user.model.UserModel
import pw.vintr.music.core.presentation.base.BaseScreenState
import pw.vintr.music.core.presentation.base.BaseViewModel
import pw.vintr.music.server.common.domain.usecase.accesscontrol.GetServerMemberListUseCase

internal class ServerMemberListViewModel(
    private val serverId: String,
    private val getServerMemberListUseCase: GetServerMemberListUseCase,
) : BaseViewModel() {

    private val _screenState = MutableStateFlow<BaseScreenState<List<UserModel>>>(
        value = BaseScreenState.Loading(),
    )
    val screenState = _screenState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        _screenState.loadWithStateHandling { getServerMemberListUseCase.invoke(serverId) }
    }

    fun refreshData() {
        _screenState.refreshWithStateHandling { getServerMemberListUseCase.invoke(serverId) }
    }

    fun openMemberDetails(member: UserModel) {
        // TODO: open
    }
}