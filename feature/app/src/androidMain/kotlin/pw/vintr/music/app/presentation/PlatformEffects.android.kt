package pw.vintr.music.app.presentation

import android.Manifest
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState

@OptIn(ExperimentalPermissionsApi::class)
@Composable
actual fun PlatformEffects(viewModel: AppViewModel) {
    val audioRecordPermissionState = rememberPermissionState(
        permission = Manifest.permission.RECORD_AUDIO,
    )

    LaunchedEffect(Unit) {
        audioRecordPermissionState.launchPermissionRequest()
    }
    LaunchedEffect(audioRecordPermissionState.status.isGranted) {
        viewModel.setAudioPermissionGranted(audioRecordPermissionState.status.isGranted)
    }
}
