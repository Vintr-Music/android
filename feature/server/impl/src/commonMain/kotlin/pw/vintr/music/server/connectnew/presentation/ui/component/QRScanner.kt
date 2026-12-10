package pw.vintr.music.server.connectnew.presentation.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
internal expect fun QRScanner(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onQRCodeScanned: (String) -> Unit = {},
)
