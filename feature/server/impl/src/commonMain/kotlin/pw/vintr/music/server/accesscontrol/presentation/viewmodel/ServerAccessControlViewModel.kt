package pw.vintr.music.server.accesscontrol.presentation.viewmodel

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import pw.vintr.music.core.presentation.base.BaseViewModel

internal class ServerAccessControlViewModel : BaseViewModel() {

    private val _screenState = MutableStateFlow(value = ServerAccessControlScreenState())

    val screenState = _screenState.asStateFlow()

    fun selectTab(tab: ServerAccessControlTab) {
        _screenState.update { it.copy(selectedTab = tab) }
    }
}

internal enum class ServerAccessControlTab {
    INVITES,
    MEMBERS,
    ;

    companion object {
        val records = listOf(INVITES, MEMBERS)
    }
}

internal data class ServerAccessControlScreenState(
    val tabs: List<ServerAccessControlTab> = ServerAccessControlTab.records,
    val selectedTab: ServerAccessControlTab = ServerAccessControlTab.INVITES,
) {
    val selectedIndex = tabs.indexOf(selectedTab)
}