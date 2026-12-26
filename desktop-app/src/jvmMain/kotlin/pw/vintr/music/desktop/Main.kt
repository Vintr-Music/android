package pw.vintr.music.desktop

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import org.jetbrains.compose.resources.painterResource
import pw.vintr.music.app.AppInitializer
import pw.vintr.music.app.presentation.App
import pw.vintr.music.core.audio.player.data.engine.BundledVlcDiscoveryDirectoryProvider
import pw.vintr.music.desktop.resources.Res
import pw.vintr.music.desktop.resources.ic_launcher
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
            icon = painterResource(Res.drawable.ic_launcher),
        ) {
            window.minimumSize = Dimension(
                MinWindowSize.width.value.toInt(),
                MinWindowSize.height.value.toInt(),
            )
            SyncWindowsTitleBarWithSystemTheme()
            App()
        }
    }
}
