package pw.vintr.music.root.presentation.ui

import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable

@Composable
internal actual fun rememberFinishApp(): () -> Unit {
    val activity = LocalActivity.current
    return { activity?.finish() }
}
