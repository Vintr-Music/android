package pw.vintr.music.desktop

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import pw.vintr.music.app.AppInitializer
import pw.vintr.music.app.presentation.App
import pw.vintr.music.core.audio.player.data.engine.BundledVlcDiscoveryDirectoryProvider
import java.awt.Dimension

private val MinWindowSize = DpSize(960.dp, 640.dp)

fun main() {
    BundledVlcDiscoveryDirectoryProvider.configureJnaLibraryPath()
    WindowsDesktopRendering.configureFromOperatingSystem()

    AppInitializer.initialize(appVersionName = "0.6.2 Preview")

    application {
        val windowState = rememberWindowState(size = MinWindowSize)

        Window(
            onCloseRequest = ::exitApplication,
            state = windowState,
            title = "Vintr Music",
        ) {
            window.minimumSize = Dimension(
                MinWindowSize.width.value.toInt(),
                MinWindowSize.height.value.toInt(),
            )
            App()
        }
    }
}
