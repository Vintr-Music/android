package pw.vintr.music.server.connectnew.presentation.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import pw.vintr.music.core.ui.kit.button.ButtonRegular
import pw.vintr.music.core.ui.kit.input.AppTextField
import pw.vintr.music.core.ui.kit.selector.SegmentControl
import pw.vintr.music.core.ui.kit.toolbar.ToolbarRegular
import pw.vintr.music.core.ui.theme.Gilroy16
import pw.vintr.music.core.ui.theme.VintrMusicExtendedTheme
import pw.vintr.music.core.ui.tools.compose.PlatformBackHandler
import pw.vintr.music.feature.server.impl.resources.Res
import pw.vintr.music.feature.server.impl.resources.add_new_server
import pw.vintr.music.feature.server.impl.resources.invite_code_hint
import pw.vintr.music.feature.server.impl.resources.invite_code_title
import pw.vintr.music.feature.server.impl.resources.point_camera_at_qr
import pw.vintr.music.feature.server.impl.resources.scanner_frame
import pw.vintr.music.feature.server.impl.resources.server_add_by_manual
import pw.vintr.music.feature.server.impl.resources.server_add_by_qr
import pw.vintr.music.feature.server.impl.resources.server_make_connection
import pw.vintr.music.feature.server.impl.resources.server_name_hint
import pw.vintr.music.feature.server.impl.resources.server_name_title
import pw.vintr.music.server.connectnew.presentation.ui.component.QRScanner
import pw.vintr.music.server.connectnew.presentation.viewmodel.ConnectNewServerTabData
import pw.vintr.music.server.connectnew.presentation.viewmodel.ConnectNewServerTabType
import pw.vintr.music.server.connectnew.presentation.viewmodel.ConnectNewServerViewModel

@Composable
internal fun ConnectNewServerScreen(
    viewModel: ConnectNewServerViewModel = koinViewModel(),
) {
    PlatformBackHandler { viewModel.navigateBack() }

    Scaffold(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.background)
            .fillMaxSize(),
        topBar = {
            ToolbarRegular(
                title = stringResource(Res.string.add_new_server),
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
                    .padding(20.dp)
                    .height(36.dp),
                items = ConnectNewServerTabType.records.map { tab ->
                    when (tab) {
                        ConnectNewServerTabType.QR -> stringResource(Res.string.server_add_by_qr)
                        ConnectNewServerTabType.MANUAL -> stringResource(Res.string.server_add_by_manual)
                    }
                },
                selectedItemIndex = screenState.value.tabData.tabType.ordinal,
                onSelectedTab = { viewModel.selectTab(ConnectNewServerTabType.records[it]) },
            )

            when (val data = screenState.value.tabData) {
                is ConnectNewServerTabData.QR -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(horizontal = 36.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(ratio = 1f),
                        ) {
                            QRScanner(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(4.dp)
                                    .clipToBounds(),
                                enabled = !screenState.value.hideQRCamera,
                                onQRCodeScanned = { viewModel.onQRCodeScanned(it) },
                            )
                            Image(
                                modifier = Modifier.fillMaxSize(),
                                painter = painterResource(Res.drawable.scanner_frame),
                                contentDescription = null,
                            )
                        }
                        Spacer(modifier = Modifier.height(28.dp))
                        Text(
                            text = stringResource(Res.string.point_camera_at_qr),
                            color = VintrMusicExtendedTheme.colors.textRegular,
                            style = Gilroy16,
                        )
                    }
                }
                is ConnectNewServerTabData.Manual -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .verticalScroll(rememberScrollState()),
                        ) {
                            Spacer(modifier = Modifier.height(8.dp))
                            AppTextField(
                                modifier = Modifier.padding(horizontal = 20.dp),
                                label = stringResource(Res.string.server_name_title),
                                hint = stringResource(Res.string.server_name_hint),
                                value = data.serverName,
                                onValueChange = { viewModel.changeServerName(it) },
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Text,
                                    capitalization = KeyboardCapitalization.Sentences,
                                    imeAction = ImeAction.Next,
                                ),
                            )
                            Spacer(modifier = Modifier.height(20.dp))
                            AppTextField(
                                modifier = Modifier.padding(horizontal = 20.dp),
                                label = stringResource(Res.string.invite_code_title),
                                hint = stringResource(Res.string.invite_code_hint),
                                value = data.inviteCode,
                                onValueChange = { viewModel.changeInviteCode(it) },
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number,
                                    imeAction = ImeAction.Done,
                                ),
                            )
                        }
                        Spacer(modifier = Modifier.height(20.dp))
                        ButtonRegular(
                            modifier = Modifier.padding(horizontal = 20.dp),
                            text = stringResource(Res.string.server_make_connection),
                            enabled = data.formIsValid,
                            onClick = { viewModel.connectManual() },
                        )
                        Spacer(modifier = Modifier.height(32.dp))
                    }
                }
            }
        }
    }
}
