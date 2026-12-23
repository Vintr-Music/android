package pw.vintr.music.menu.presentation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import pw.vintr.music.core.presentation.component.ScreenStateLayout
import pw.vintr.music.core.ui.kit.button.ButtonSecondary
import pw.vintr.music.core.ui.kit.button.ButtonSecondarySize
import pw.vintr.music.core.ui.kit.button.ButtonSimpleIcon
import pw.vintr.music.core.ui.kit.dimen.LocalContentInsets
import pw.vintr.music.core.ui.kit.menu.MenuItemIconified
import pw.vintr.music.core.ui.kit.modifier.cardContainer
import pw.vintr.music.core.ui.resources.Res as CoreUiRes
import pw.vintr.music.core.ui.resources.ic_exit
import pw.vintr.music.core.ui.resources.ic_forward
import pw.vintr.music.core.ui.resources.ic_info
import pw.vintr.music.core.ui.resources.ic_settings
import pw.vintr.music.core.ui.theme.Bee0
import pw.vintr.music.core.ui.theme.Gilroy16
import pw.vintr.music.core.ui.theme.Gilroy32
import pw.vintr.music.core.ui.theme.VintrMusicExtendedTheme
import pw.vintr.music.feature.menu.impl.resources.Res
import pw.vintr.music.feature.menu.impl.resources.about_description
import pw.vintr.music.feature.menu.impl.resources.about_title
import pw.vintr.music.feature.menu.impl.resources.access_control
import pw.vintr.music.feature.menu.impl.resources.selected_server
import pw.vintr.music.feature.menu.impl.resources.settings
import pw.vintr.music.feature.menu.impl.resources.settings_description
import pw.vintr.music.menu.presentation.viewmodel.MenuViewModel
import pw.vintr.music.server.common.presentation.ui.component.ServerItem

@Composable
internal fun MenuScreen(
    viewModel: MenuViewModel = koinViewModel(),
) {
    val screenState = viewModel.screenState.collectAsState()
    val contentInsets = LocalContentInsets.current

    Box(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .fillMaxSize(),
    ) {
        ScreenStateLayout(
            state = screenState.value,
            errorRetryAction = { viewModel.loadData() },
        ) { state ->
            val screenData = state.data

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = contentInsets.bottom),
            ) {
                Spacer(modifier = Modifier.height(40.dp))
                Row(
                    modifier = Modifier.padding(
                        start = 20.dp + contentInsets.start,
                        end = 20.dp + contentInsets.end,
                    ),
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        modifier = Modifier.weight(1f),
                        text = screenData.user.fullName,
                        style = Gilroy32,
                        color = VintrMusicExtendedTheme.colors.textRegular,
                    )
                    ButtonSimpleIcon(
                        icon = CoreUiRes.drawable.ic_exit,
                        size = 36.dp,
                        iconModifier = Modifier.padding(6.dp),
                        onClick = { viewModel.openLogoutDialog() },
                    )
                }
                Spacer(modifier = Modifier.height(28.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = 20.dp + contentInsets.start,
                            end = 20.dp + contentInsets.end,
                            top = 20.dp,
                            bottom = 20.dp,
                        )
                        .cardContainer(onClick = { viewModel.openServerSelection() }),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(20.dp),
                        ) {
                            Text(
                                modifier = Modifier.fillMaxWidth(),
                                text = stringResource(Res.string.selected_server),
                                style = Gilroy16,
                                color = VintrMusicExtendedTheme.colors.textRegular,
                            )
                            ServerItem(server = screenData.server)
                        }
                        Icon(
                            painter = painterResource(CoreUiRes.drawable.ic_forward),
                            contentDescription = null,
                            tint = Bee0,
                        )
                    }
                    if (screenData.server.haveAccessControl) {
                        ButtonSecondary(
                            text = stringResource(Res.string.access_control),
                            size = ButtonSecondarySize.MEDIUM,
                        ) { viewModel.openAccessControl(screenData.server) }
                    }
                }
                Spacer(modifier = Modifier.height(28.dp))

                MenuItemIconified(
                    modifier = Modifier
                        .clickable { viewModel.openSettings() }
                        .padding(
                            start = 28.dp + contentInsets.start,
                            end = 28.dp + contentInsets.end,
                            top = 8.dp,
                            bottom = 8.dp,
                        ),
                    title = stringResource(Res.string.settings),
                    subtitle = stringResource(Res.string.settings_description),
                    icon = CoreUiRes.drawable.ic_settings,
                )
                Spacer(modifier = Modifier.height(8.dp))
                MenuItemIconified(
                    modifier = Modifier
                        .clickable { viewModel.openAbout() }
                        .padding(
                            start = 28.dp + contentInsets.start,
                            end = 28.dp + contentInsets.end,
                            top = 8.dp,
                            bottom = 8.dp,
                        ),
                    title = stringResource(Res.string.about_title),
                    subtitle = stringResource(
                        Res.string.about_description,
                        viewModel.versionName,
                    ),
                    icon = CoreUiRes.drawable.ic_info,
                )
            }
        }
    }
}
