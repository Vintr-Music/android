package pw.vintr.music.root.presentation.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch
import pw.vintr.music.core.audio.player.domain.model.state.PlayerStateHolderModel
import pw.vintr.music.core.ui.kit.dimen.DimensDp
import pw.vintr.music.core.ui.kit.sliding.BottomSheetScaffold
import pw.vintr.music.core.ui.kit.sliding.BottomSheetScaffoldState
import pw.vintr.music.core.ui.kit.sliding.rememberBottomSheetScaffoldState
import pw.vintr.music.nowplaying.player.presentation.navigation.NowPlayingNavigationScreen
import pw.vintr.music.nowplaying.player.presentation.navigation.nowPlayingPlayerEntry

@OptIn(ExperimentalMaterialApi::class)
@Composable
internal fun NowPlayingLayout(
    modifier: Modifier = Modifier,
    state: PlayerStateHolderModel,
    onControlClick: () -> Unit,
    onSeekToTrack: (Int) -> Unit,
    scaffoldState: BottomSheetScaffoldState = rememberBottomSheetScaffoldState(),
    bottomNavigation: @Composable (Modifier) -> Unit = {},
    content: @Composable (Modifier) -> Unit,
) {
    val coroutineScope = rememberCoroutineScope()
    val nowPlayingNavController = rememberNavController()

    val bottomInset = with(LocalDensity.current) {
        WindowInsets.navigationBars.getBottom(density = this).toDp()
    }
    val keyboardInset = with(LocalDensity.current) {
        WindowInsets.ime.getBottom(density = this).toDp()
    }

    val absoluteNavBarHeightDp = DimensDp.bottomNavigationHeight + bottomInset

    val showNowPlaying = state.currentTrack != null
    val miniNowPlayingHeight = animateDpAsState(
        targetValue = if (showNowPlaying) {
            DimensDp.nowMiniPlayingHeight + absoluteNavBarHeightDp
        } else {
            absoluteNavBarHeightDp
        },
        label = "Now playing collapsed height",
    )

    val boundedProgress = scaffoldState.bottomSheetState.progress
        .coerceIn(0f, 1f)
    val expandProgress = if (scaffoldState.bottomSheetState.isExpanded) {
        1 - boundedProgress
    } else {
        boundedProgress
    }
    val collapseProgress = (1 - expandProgress)

    Box(modifier = modifier.fillMaxSize()) {
        BottomSheetScaffold(
            modifier = Modifier.fillMaxSize(),
            scaffoldState = scaffoldState,
            sheetContent = {
                Box(
                    modifier = Modifier.fillMaxSize(),
                ) {
                    Box(
                        modifier = Modifier
                            .alpha(expandProgress)
                            .fillMaxSize(),
                    ) {
                        NavHost(
                            navController = nowPlayingNavController,
                            startDestination = NowPlayingNavigationScreen.route,
                        ) {
                            nowPlayingPlayerEntry()
                        }
                    }
                    BottomNowPlaying(
                        modifier = Modifier.alpha(collapseProgress),
                        state = state,
                        onClick = {
                            coroutineScope.launch {
                                scaffoldState.bottomSheetState.expand()
                            }
                        },
                        onControlClick = onControlClick,
                        onSeekToTrack = onSeekToTrack,
                    )
                }
            },
            sheetBackgroundColor = MaterialTheme.colorScheme.background,
            backgroundColor = Color.Transparent,
            sheetElevation = 0.dp,
            sheetPeekHeight = miniNowPlayingHeight.value,
            content = {
                val contentBottomPadding = if (miniNowPlayingHeight.value > keyboardInset) {
                    miniNowPlayingHeight.value
                } else {
                    keyboardInset
                }
                content(
                    Modifier
                        .fillMaxSize()
                        .padding(bottom = contentBottomPadding)
                        .consumeWindowInsets(PaddingValues(bottom = contentBottomPadding)),
                )
            },
        )

        val hideNavBar = expandProgress > 0.2f

        AnimatedVisibility(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter),
            enter = fadeIn(),
            exit = fadeOut(),
            visible = !hideNavBar,
        ) {
            bottomNavigation(Modifier)
        }
    }
}
