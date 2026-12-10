package pw.vintr.music.server.connectnew.presentation.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
internal actual fun QRScanner(
    modifier: Modifier,
    enabled: Boolean,
    onQRCodeScanned: (String) -> Unit,
) {
    Box(modifier = modifier)
}
