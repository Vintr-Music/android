package pw.vintr.music.app

import androidx.compose.ui.window.ComposeUIViewController
import platform.UIKit.UIViewController
import pw.vintr.music.app.presentation.App

fun MainViewController(): UIViewController = ComposeUIViewController { App() }
