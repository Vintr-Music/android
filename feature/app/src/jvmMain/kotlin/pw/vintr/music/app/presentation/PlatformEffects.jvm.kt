package pw.vintr.music.app.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect

@Composable
actual fun PlatformEffects(viewModel: AppViewModel) {
    LaunchedEffect(Unit) {
        viewModel.setAudioPermissionGranted(true)
    }
}
