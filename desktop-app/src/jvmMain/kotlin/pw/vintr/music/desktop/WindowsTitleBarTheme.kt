package pw.vintr.music.desktop

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.window.FrameWindowScope
import com.sun.jna.Library
import com.sun.jna.Native
import com.sun.jna.Pointer
import com.sun.jna.ptr.IntByReference
import java.awt.Window
import java.awt.event.WindowAdapter
import java.awt.event.WindowEvent

private const val DWMWA_USE_IMMERSIVE_DARK_MODE = 20
private const val DWMWA_USE_IMMERSIVE_DARK_MODE_BEFORE_20H1 = 19
private const val S_OK = 0
private const val DWM_BOOL_SIZE_BYTES = 4

@Composable
internal fun FrameWindowScope.SyncWindowsTitleBarWithSystemTheme() {
    if (!isWindows()) return

    val darkTheme = isSystemInDarkTheme()

    DisposableEffect(window, darkTheme) {
        val applyTheme = { applyWindowsTitleBarTheme(window, darkTheme) }
        val listener = object : WindowAdapter() {
            override fun windowOpened(event: WindowEvent) {
                applyTheme()
            }
        }

        window.addWindowListener(listener)
        if (window.isDisplayable) {
            applyTheme()
        }

        onDispose {
            window.removeWindowListener(listener)
        }
    }
}

private fun applyWindowsTitleBarTheme(window: Window, darkTheme: Boolean) {
    runCatching {
        val hwnd = Native.getWindowPointer(window) ?: return
        if (Pointer.nativeValue(hwnd) == 0L) return

        val enabled = IntByReference(if (darkTheme) 1 else 0)
        val dwmapi = Dwmapi.INSTANCE
        val result = dwmapi.DwmSetWindowAttribute(
            hwnd,
            DWMWA_USE_IMMERSIVE_DARK_MODE,
            enabled.pointer,
            DWM_BOOL_SIZE_BYTES,
        )
        if (result != S_OK) {
            dwmapi.DwmSetWindowAttribute(
                hwnd,
                DWMWA_USE_IMMERSIVE_DARK_MODE_BEFORE_20H1,
                enabled.pointer,
                DWM_BOOL_SIZE_BYTES,
            )
        }
    }
}

private fun isWindows(): Boolean {
    return System.getProperty("os.name")
        ?.startsWith("Windows", ignoreCase = true) == true
}

private interface Dwmapi : Library {
    fun DwmSetWindowAttribute(
        hwnd: Pointer,
        dwAttribute: Int,
        pvAttribute: Pointer,
        cbAttribute: Int,
    ): Int

    companion object {
        val INSTANCE: Dwmapi = Native.load("dwmapi", Dwmapi::class.java)
    }
}
