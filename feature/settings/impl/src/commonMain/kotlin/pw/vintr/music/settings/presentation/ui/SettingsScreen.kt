package pw.vintr.music.settings.presentation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import pw.vintr.music.core.ui.kit.dimen.LocalContentInsets
import pw.vintr.music.core.ui.kit.menu.MenuItem
import pw.vintr.music.core.ui.kit.menu.MenuItemSwitchable
import pw.vintr.music.core.ui.kit.menu.MenuSectionTitle
import pw.vintr.music.core.ui.kit.toolbar.ToolbarRegular
import pw.vintr.music.feature.settings.impl.resources.Res
import pw.vintr.music.feature.settings.impl.resources.equalizer
import pw.vintr.music.feature.settings.impl.resources.equalizer_description
import pw.vintr.music.feature.settings.impl.resources.settings
import pw.vintr.music.feature.settings.impl.resources.settings_playback_section
import pw.vintr.music.feature.settings.impl.resources.settings_speaker_notification_message
import pw.vintr.music.feature.settings.impl.resources.settings_speaker_notification_title
import pw.vintr.music.settings.presentation.viewmodel.SettingsViewModel

@Composable
internal fun SettingsScreen(
    viewModel: SettingsViewModel = koinViewModel(),
) {
    val contentInsets = LocalContentInsets.current

    Scaffold(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.background)
            .fillMaxSize(),
        topBar = {
            ToolbarRegular(
                title = stringResource(Res.string.settings),
                onBackPressed = { viewModel.navigateBack() },
            )
        },
    ) {
        val screenState = viewModel.screenState.collectAsState()

        Column(
            modifier = Modifier
                .padding(it)
                .verticalScroll(rememberScrollState())
                .padding(
                    top = 24.dp,
                    bottom = 24.dp + contentInsets.bottom,
                ),
        ) {
            MenuSectionTitle(
                modifier = Modifier.padding(
                    start = 20.dp + contentInsets.start,
                    end = 20.dp + contentInsets.end,
                ),
                title = stringResource(Res.string.settings_playback_section),
            )
            Spacer(modifier = Modifier.height(14.dp))
            MenuItem(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.openEqualizer() }
                    .padding(
                        start = 20.dp + contentInsets.start,
                        end = 20.dp + contentInsets.end,
                        top = 4.dp,
                        bottom = 4.dp,
                    ),
                title = stringResource(Res.string.equalizer),
                subtitle = stringResource(Res.string.equalizer_description),
            )
            Spacer(modifier = Modifier.height(14.dp))
            MenuItemSwitchable(
                modifier = Modifier
                    .clickable {
                        viewModel.setNeedSpeakerNotification(
                            !screenState.value.needSpeakerNotification
                        )
                    }
                    .padding(
                        start = 20.dp + contentInsets.start,
                        end = 20.dp + contentInsets.end,
                    ),
                title = stringResource(Res.string.settings_speaker_notification_title),
                subtitle = stringResource(Res.string.settings_speaker_notification_message),
                checked = screenState.value.needSpeakerNotification,
                onCheckedChange = { value -> viewModel.setNeedSpeakerNotification(value) },
            )
        }
    }
}
