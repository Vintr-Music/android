package pw.vintr.music.server.invite.domain.qr

import androidx.compose.ui.graphics.ImageBitmap

internal actual fun generateQrImageBitmap(
    data: String,
    widthPx: Int,
    heightPx: Int,
): ImageBitmap = ImageBitmap(widthPx.coerceAtLeast(1), heightPx.coerceAtLeast(1))
