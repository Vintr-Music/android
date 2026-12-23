package pw.vintr.music.equalizer.presentation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import pw.vintr.music.core.presentation.component.ScreenStateLayout
import pw.vintr.music.core.ui.kit.dimen.LocalContentInsets
import pw.vintr.music.core.ui.kit.equalizer.EqualizerBandSlider
import pw.vintr.music.core.ui.kit.menu.MenuItemSwitchable
import pw.vintr.music.core.ui.kit.menu.MenuSectionTitle
import pw.vintr.music.core.ui.kit.toolbar.ToolbarRegular
import pw.vintr.music.core.ui.tools.extension.scaffoldPadding
import pw.vintr.music.equalizer.presentation.viewmodel.EqualizerViewModel
import pw.vintr.music.feature.equalizer.impl.resources.Res
import pw.vintr.music.feature.equalizer.impl.resources.equalizer
import pw.vintr.music.feature.equalizer.impl.resources.manual_tuning
import pw.vintr.music.feature.equalizer.impl.resources.use_equalizer

@Composable
internal fun EqualizerScreen(
    viewModel: EqualizerViewModel = koinViewModel(),
) {
    val screenState = viewModel.screenState.collectAsState()
    val contentInsets = LocalContentInsets.current

    Scaffold(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.background)
            .fillMaxSize(),
        topBar = {
            ToolbarRegular(
                title = stringResource(Res.string.equalizer),
                onBackPressed = { viewModel.navigateBack() },
            )
        },
    ) { scaffoldPadding ->
        ScreenStateLayout(
            modifier = Modifier.padding(scaffoldPadding),
            state = screenState.value,
            errorRetryAction = { viewModel.initializeEqualizer() },
        ) { state ->
            val equalizerData = state.data

            Column(
                modifier = Modifier
                    .scaffoldPadding(scaffoldPadding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(
                        top = 24.dp,
                        bottom = 24.dp + contentInsets.bottom,
                    ),
            ) {
                MenuItemSwitchable(
                    modifier = Modifier
                        .clickable { viewModel.changeUseEqualizer(!equalizerData.enabled) }
                        .padding(
                            start = 20.dp + contentInsets.start,
                            end = 20.dp + contentInsets.end,
                        ),
                    title = stringResource(Res.string.use_equalizer),
                    checked = equalizerData.enabled,
                    onCheckedChange = { viewModel.changeUseEqualizer(it) },
                )
                Spacer(modifier = Modifier.height(40.dp))
                MenuSectionTitle(
                    modifier = Modifier.padding(
                        start = 20.dp + contentInsets.start,
                        end = 20.dp + contentInsets.end,
                    ),
                    title = stringResource(Res.string.manual_tuning),
                )
                Spacer(modifier = Modifier.height(20.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = 20.dp + contentInsets.start,
                            end = 20.dp + contentInsets.end,
                        ),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    equalizerData.bands.forEach { band ->
                        EqualizerBandSlider(
                            modifier = Modifier.weight(1f),
                            isActive = equalizerData.enabled,
                            currentLevel = band.currentLevel.toFloat(),
                            lowerLevel = band.lowerLevel.toFloat(),
                            upperLevel = band.upperLevel.toFloat(),
                            centerFrequency = band.centerFrequency,
                            onValueChange = { viewModel.changeBandLevel(band, it) },
                            onValueChangeFinished = { viewModel.applyChanges() },
                        )
                    }
                }
            }
        }
    }
}
