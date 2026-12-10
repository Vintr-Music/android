package pw.vintr.music.server.invite.presentation.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import pw.vintr.music.core.ui.kit.loader.LoaderScreen
import pw.vintr.music.core.ui.kit.modifier.dialogContainer
import pw.vintr.music.core.ui.tools.compose.PlatformBackHandler
import pw.vintr.music.server.common.domain.model.ServerInviteModel
import pw.vintr.music.server.invite.presentation.viewmodel.ServerInviteDetailsViewModel

@Composable
internal fun ServerInviteDetailsBottomSheet(
    invite: ServerInviteModel,
    viewModel: ServerInviteDetailsViewModel = koinViewModel { parametersOf(invite) },
) {
    PlatformBackHandler { viewModel.navigateBack() }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .dialogContainer()
            .verticalScroll(rememberScrollState()),
    ) {
        val state = viewModel.screenState.collectAsState()
        var size by remember<MutableState<IntSize?>> { mutableStateOf(value = null) }

        LaunchedEffect(key1 = size) {
            size?.let { lockedSize ->
                viewModel.loadQR(
                    widthPx = lockedSize.width,
                    heightPx = lockedSize.height,
                )
            }
        }

        Box(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth()
                .aspectRatio(ratio = 1f)
                .clip(RoundedCornerShape(4.dp))
                .onGloballyPositioned { size = it.size },
            contentAlignment = Alignment.Center,
        ) {
            state.value.qrImage?.let { image ->
                Image(
                    modifier = Modifier.fillMaxSize(),
                    bitmap = image,
                    contentScale = ContentScale.Crop,
                    contentDescription = null,
                )
            } ?: run {
                LoaderScreen()
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
        ServerInviteData(
            modifier = Modifier.fillMaxWidth(),
            state.value.invite,
        )
    }
}
