package pw.vintr.music.server.selection.presentation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import pw.vintr.music.core.navigation.navigator.NavigatorType
import pw.vintr.music.core.presentation.component.ScreenStateLayout
import pw.vintr.music.core.ui.kit.button.ButtonRegular
import pw.vintr.music.core.ui.kit.button.ButtonText
import pw.vintr.music.core.ui.kit.toolbar.ToolbarPrimaryMount
import pw.vintr.music.core.ui.kit.toolbar.ToolbarRegular
import pw.vintr.music.core.ui.theme.Gilroy32
import pw.vintr.music.core.ui.tools.compose.StatusBarEffect
import pw.vintr.music.feature.server.impl.resources.Res
import pw.vintr.music.feature.server.impl.resources.add_new_server
import pw.vintr.music.feature.server.impl.resources.common_confirm
import pw.vintr.music.feature.server.impl.resources.select_server
import pw.vintr.music.feature.server.impl.resources.servers
import pw.vintr.music.server.selection.presentation.ui.component.ServerSelectableItem
import pw.vintr.music.server.selection.presentation.viewmodel.ServerSelectionViewModel

@Composable
internal fun ServerSelectionScreen(
    isInitializeMode: Boolean = true,
    viewModel: ServerSelectionViewModel = koinViewModel(),
) {
    val statusBarHeight = with(LocalDensity.current) {
        WindowInsets.statusBars.getTop(density = this).toDp()
    }
    val barHeight = statusBarHeight + 120.dp
    val screenState = viewModel.screenState.collectAsState()

    if (isInitializeMode) {
        StatusBarEffect(useDarkIcons = true)
    }

    Column(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.background)
            .fillMaxSize(),
    ) {
        if (isInitializeMode) {
            SelectServerBar(modifier = Modifier.height(barHeight))
        } else {
            ToolbarRegular(
                title = stringResource(Res.string.servers),
                onBackPressed = { viewModel.navigateBack(NavigatorType.Root) },
            )
        }

        ScreenStateLayout(
            state = screenState.value,
            errorRetryAction = { viewModel.loadData() },
        ) { state ->
            val screenData = state.data

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
            ) {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(vertical = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(28.dp),
                ) {
                    items(screenData.servers) { server ->
                        ServerSelectableItem(
                            server = server,
                            selected = screenData.selection == server,
                            canShowAccessControlButton = !isInitializeMode,
                            onAccessControlClick = { viewModel.openAccessControl(server) },
                            onClick = { viewModel.selectServer(server) },
                        )
                    }
                }
                ButtonRegular(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    text = stringResource(Res.string.common_confirm),
                    enabled = screenData.formIsValid,
                    onClick = { viewModel.confirmSelection() },
                )
                Spacer(modifier = Modifier.height(20.dp))
                ButtonText(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    text = stringResource(Res.string.add_new_server),
                    onClick = { viewModel.openAddNewServer() },
                )
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
private fun SelectServerBar(modifier: Modifier) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.TopStart,
    ) {
        ToolbarPrimaryMount(
            leftInset = 40.dp,
            rightInset = 60.dp,
        )
        Text(
            modifier = Modifier
                .statusBarsPadding()
                .padding(top = 20.dp, start = 16.dp, end = 16.dp),
            text = stringResource(Res.string.select_server),
            maxLines = 1,
            style = Gilroy32,
        )
    }
}