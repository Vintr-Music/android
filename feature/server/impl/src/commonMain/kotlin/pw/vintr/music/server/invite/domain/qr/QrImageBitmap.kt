package pw.vintr.music.server.invite.domain.qr

import androidx.compose.ui.graphics.ImageBitmap

internal expect fun generateQrImageBitmap(
    data: String,
    widthPx: Int,
    heightPx: Int,
): ImageBitmap
