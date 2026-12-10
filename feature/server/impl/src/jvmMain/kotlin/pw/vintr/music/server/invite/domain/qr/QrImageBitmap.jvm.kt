package pw.vintr.music.server.invite.domain.qr

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import java.awt.image.BufferedImage

internal actual fun generateQrImageBitmap(
    data: String,
    widthPx: Int,
    heightPx: Int,
): ImageBitmap {
    val bitMatrix = QRCodeWriter().encode(
        data,
        BarcodeFormat.QR_CODE,
        widthPx.coerceAtLeast(1),
        heightPx.coerceAtLeast(1),
    )
    val width = bitMatrix.width
    val height = bitMatrix.height
    val image = BufferedImage(width, height, BufferedImage.TYPE_INT_RGB)

    for (y in 0 until height) {
        for (x in 0 until width) {
            image.setRGB(x, y, if (bitMatrix.get(x, y)) 0x000000 else 0xFFFFFF)
        }
    }

    return image.toComposeImageBitmap()
}
