package pw.vintr.music.home.presentation.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.crossfade
import coil3.size.Size
import org.jetbrains.compose.resources.stringResource
import pw.vintr.music.core.audio.visualizer.domain.model.VisualizerState
import pw.vintr.music.core.ui.kit.dimen.LocalContentInsets
import pw.vintr.music.core.ui.kit.modifier.artworkGradientOverlayBackground
import pw.vintr.music.core.ui.kit.toolbar.collapsing.CollapsingLayoutState
import pw.vintr.music.core.ui.kit.visualizer.Visualizer
import pw.vintr.music.core.ui.theme.Gilroy24
import pw.vintr.music.core.ui.theme.VintrMusicExtendedTheme
import pw.vintr.music.home.presentation.model.FlowPlayingState
import pw.vintr.music.home.presentation.model.MainPageWelcomePresentationModel

private val VisualizerHeight = 80.dp

@Composable
internal fun HomeHeader(
    modifier: Modifier = Modifier,
    collapsingState: CollapsingLayoutState,
    welcomeState: MainPageWelcomePresentationModel,
    flowPlayingState: FlowPlayingState,
    visualizerState: VisualizerState,
    onHeaderSizeChanged: () -> Unit = {},
    onChangeFlowPlayerState: () -> Unit = {},
    onShuffleFlowClick: () -> Unit = {},
) {
    val currentTrack = flowPlayingState.playingTrack
    val contentInsets = LocalContentInsets.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .onSizeChanged { onHeaderSizeChanged() }
    ) {
        if (currentTrack != null) {
            AsyncImage(
                modifier = Modifier.matchParentSize(),
                model = ImageRequest.Builder(LocalPlatformContext.current)
                    .data(currentTrack.artworkUrl)
                    .size(Size.ORIGINAL)
                    .crossfade(enable = true)
                    .build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .artworkGradientOverlayBackground(
                        top = 1f - (0.5f * collapsingState.toolbarState.progress)
                    )
            )
        }

        Column(
            modifier = Modifier
                .statusBarsPadding()
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(
                    start = contentInsets.start,
                    end = contentInsets.end,
                ),
        ) {
            Spacer(Modifier.height(20.dp))
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(welcomeState.titleRes),
                style = Gilroy24,
                color = VintrMusicExtendedTheme.colors.textRegular,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(36.dp))

            FlowPlayer(
                playerStatus = flowPlayingState.playerStatus,
                currentSessionIsFlow = flowPlayingState.currentIsFlow,
                onChangePlayerState = onChangeFlowPlayerState,
                onShuffleClick = onShuffleFlowClick,
            )
            Spacer(Modifier.height(28.dp))

            if (visualizerState.enabled) {
                Visualizer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(VisualizerHeight),
                    bytes = visualizerState.bytes,
                )
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
    )
}
