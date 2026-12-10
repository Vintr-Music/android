package pw.vintr.music.server.accesscontrol.presentation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import pw.vintr.music.core.ui.kit.selector.SegmentControl
import pw.vintr.music.core.ui.kit.toolbar.ToolbarRegular
import pw.vintr.music.feature.server.impl.resources.Res
import pw.vintr.music.feature.server.impl.resources.access_control
import pw.vintr.music.feature.server.impl.resources.invites
import pw.vintr.music.feature.server.impl.resources.members
import pw.vintr.music.server.accesscontrol.presentation.viewmodel.ServerAccessControlTab
import pw.vintr.music.server.accesscontrol.presentation.viewmodel.ServerAccessControlViewModel
import pw.vintr.music.server.invite.presentation.ui.ServerInviteListTab
import pw.vintr.music.server.members.presentation.ui.ServerMemberListTab

@Composable
internal fun ServerAccessControlScreen(
    serverId: String,
    viewModel: ServerAccessControlViewModel = koinViewModel(),
) {
    Scaffold(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.background)
            .fillMaxSize(),
        topBar = {
            ToolbarRegular(
                title = stringResource(Res.string.access_control),
                onBackPressed = { viewModel.navigateBack() },
            )
        },
    ) { scaffoldPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .padding(scaffoldPadding),
        ) {
            val screenState = viewModel.screenState.collectAsState()

            SegmentControl(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 20.dp, start = 20.dp, end = 20.dp, bottom = 8.dp)
                    .height(36.dp),
                items = screenState.value.tabs.map { tab ->
                    when (tab) {
                        ServerAccessControlTab.INVITES -> stringResource(Res.string.invites)
                        ServerAccessControlTab.MEMBERS -> stringResource(Res.string.members)
                    }
                },
                selectedItemIndex = screenState.value.selectedIndex,
                onSelectedTab = { viewModel.selectTab(screenState.value.tabs[it]) },
            )
            when (screenState.value.selectedTab) {
                ServerAccessControlTab.INVITES -> ServerInviteListTab(serverId)
                ServerAccessControlTab.MEMBERS -> ServerMemberListTab(serverId)
            }
        }
    }
}