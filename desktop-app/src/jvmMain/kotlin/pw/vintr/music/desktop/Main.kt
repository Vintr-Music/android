package pw.vintr.music.desktop

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import pw.vintr.music.app.AppInitializer
import pw.vintr.music.app.presentation.App
import pw.vintr.music.core.audio.player.data.engine.BundledVlcDiscoveryDirectoryProvider

fun main() {
    BundledVlcDiscoveryDirectoryProvider.configureJnaLibraryPath()

    AppInitializer.initialize(appVersionName = "0.6.2 Preview")

    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "Vintr Music",
        ) {
            App()
        }
    }
}
