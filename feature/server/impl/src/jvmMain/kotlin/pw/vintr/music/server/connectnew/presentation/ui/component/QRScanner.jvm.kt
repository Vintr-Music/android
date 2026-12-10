package pw.vintr.music.server.connectnew.presentation.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.LuminanceSource
import com.google.zxing.MultiFormatReader
import com.google.zxing.common.HybridBinarizer
import java.awt.FileDialog
import java.awt.Frame
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO
import org.jetbrains.compose.resources.stringResource
import pw.vintr.music.core.ui.kit.button.ButtonRegular
import pw.vintr.music.core.ui.theme.Gilroy14
import pw.vintr.music.core.ui.theme.VintrMusicExtendedTheme
import pw.vintr.music.feature.server.impl.resources.Res
import pw.vintr.music.feature.server.impl.resources.qr_not_found_in_image
import pw.vintr.music.feature.server.impl.resources.select_qr_image

@Composable
internal actual fun QRScanner(
    modifier: Modifier,
    enabled: Boolean,
    onQRCodeScanned: (String) -> Unit,
) {
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val selectImageLabel = stringResource(Res.string.select_qr_image)
    val notFoundLabel = stringResource(Res.string.qr_not_found_in_image)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ButtonRegular(
            text = selectImageLabel,
            enabled = enabled,
            onClick = {
                errorMessage = null
                val file = pickImageFile(title = selectImageLabel) ?: return@ButtonRegular
                val scanned = decodeQrFromImageFile(file)
                if (scanned != null) {
                    onQRCodeScanned(scanned)
                } else {
                    errorMessage = notFoundLabel
                }
            },
        )
        errorMessage?.let { message ->
            Text(
                modifier = Modifier.padding(top = 12.dp),
                text = message,
                style = Gilroy14,
                color = VintrMusicExtendedTheme.colors.textSecondary,
            )
        }
    }
}

private fun pickImageFile(title: String): File? {
    val dialog = FileDialog(null as Frame?, title, FileDialog.LOAD).apply {
        setFilenameFilter { _, name ->
            name.endsWith(".png", ignoreCase = true) ||
                name.endsWith(".jpg", ignoreCase = true) ||
                name.endsWith(".jpeg", ignoreCase = true) ||
                name.endsWith(".webp", ignoreCase = true) ||
                name.endsWith(".bmp", ignoreCase = true) ||
                name.endsWith(".gif", ignoreCase = true)
        }
        isVisible = true
    }

    val fileName = dialog.file ?: return null
    val directory = dialog.directory ?: return null
    return File(directory, fileName).takeIf { it.isFile }
}

private fun decodeQrFromImageFile(file: File): String? {
    val image = runCatching { ImageIO.read(file) }.getOrNull() ?: return null
    return decodeQrFromBufferedImage(image)
}

private fun decodeQrFromBufferedImage(image: BufferedImage): String? {
    val source = BufferedImageLuminanceSource(image)
    val bitmap = BinaryBitmap(HybridBinarizer(source))
    return runCatching {
        MultiFormatReader().apply {
            setHints(
                mapOf(
                    DecodeHintType.POSSIBLE_FORMATS to arrayListOf(BarcodeFormat.QR_CODE),
                    DecodeHintType.TRY_HARDER to true,
                ),
            )
        }.decode(bitmap).text
    }.getOrNull()
}

private class BufferedImageLuminanceSource(
    image: BufferedImage,
) : LuminanceSource(image.width, image.height) {

    private val luminances: ByteArray

    init {
        val width = image.width
        val height = image.height
        val pixels = IntArray(width * height)
        image.getRGB(0, 0, width, height, pixels, 0, width)

        luminances = ByteArray(width * height)
        for (i in pixels.indices) {
            val pixel = pixels[i]
            val r = (pixel shr 16) and 0xFF
            val g = (pixel shr 8) and 0xFF
            val b = pixel and 0xFF
            luminances[i] = ((r + g + g + b) shr 2).toByte()
        }
    }

    override fun getRow(y: Int, row: ByteArray?): ByteArray {
        require(y in 0 until height) { "Requested row is outside the image: $y" }
        val width = width
        val output = if (row == null || row.size < width) ByteArray(width) else row
        System.arraycopy(luminances, y * width, output, 0, width)
        return output
    }

    override fun getMatrix(): ByteArray = luminances
}
