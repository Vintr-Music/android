package pw.vintr.music.server.invite.domain.qr

import android.graphics.Bitmap
import android.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter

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
    val pixels = IntArray(width * height)

    for (y in 0 until height) {
        for (x in 0 until width) {
            pixels[y * width + x] = if (bitMatrix.get(x, y)) Color.BLACK else Color.WHITE
        }
    }

    return Bitmap
        .createBitmap(width, height, Bitmap.Config.ARGB_8888)
        .apply { setPixels(pixels, 0, width, 0, 0, width, height) }
        .asImageBitmap()
}
