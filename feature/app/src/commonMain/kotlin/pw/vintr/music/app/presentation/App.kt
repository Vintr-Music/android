package pw.vintr.music.app.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import pw.vintr.music.albumactionsheet.presentation.navigation.albumActionSheetEntry
import pw.vintr.music.confirmdialog.presentation.navigation.confirmDialogEntry
import pw.vintr.music.core.navigation.bottomSheet.ModalBottomSheetLayout
import pw.vintr.music.core.navigation.bottomSheet.rememberBottomSheetNavigator
import pw.vintr.music.core.navigation.navigator.Navigator
import pw.vintr.music.core.navigation.navigator.NavigatorEffect
import pw.vintr.music.core.navigation.navigator.NavigatorType
import pw.vintr.music.core.navigation.screen.Screen as NavigationScreen
import pw.vintr.music.core.ui.kit.alert.Alert
import pw.vintr.music.core.ui.theme.Bee1
import pw.vintr.music.core.ui.theme.VintrMusicTheme
import pw.vintr.music.core.ui.tools.extension.noRippleClickable
import pw.vintr.music.login.presentation.navigation.LoginNavigationScreen
import pw.vintr.music.login.presentation.navigation.loginEntry
import pw.vintr.music.nowplaying.common.presentation.navigation.nowPlayingSheetEntries
import pw.vintr.music.playlist.common.presentation.navigation.playlistSheetEntries
import pw.vintr.music.register.presentation.navigation.registerEntry
import pw.vintr.music.root.presentation.navigation.RootNavigationScreen
import pw.vintr.music.root.presentation.navigation.rootEntry
import pw.vintr.music.server.common.presentation.navigation.serverContentEntries
import pw.vintr.music.server.common.presentation.navigation.serverSheetEntries
import pw.vintr.music.server.selection.presentation.navigation.ServerSelectionNavigationScreen
import pw.vintr.music.trackactionsheet.presentation.navigation.trackActionSheetEntry
import kotlin.time.Duration.Companion.milliseconds

private const val TRANSITION_DURATION = 300

private const val ALERT_SHOW_DURATION = 2500L

@Composable
fun App(
    viewModel: AppViewModel = koinViewModel(),
) {
    val initialState = viewModel.initialState.collectAsState()

    val bottomSheetNavigator = rememberBottomSheetNavigator(skipHalfExpanded = true)
    val navController = rememberNavController(bottomSheetNavigator)

    PlatformEffects(viewModel = viewModel)

    VintrMusicTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            ModalBottomSheetLayout(
                bottomSheetNavigator = bottomSheetNavigator,
                sheetContentColor = Color.Transparent,
                sheetBackgroundColor = Color.Transparent,
                scrimColor = MaterialTheme.colorScheme.background.copy(alpha = 0.9f),
                sheetElevation = 0.dp,
            ) {
                AppNavigation(
                    navController = navController,
                    rootScreen = when (initialState.value) {
                        AppInitialState.Authorized -> RootNavigationScreen
                        AppInitialState.Login -> LoginNavigationScreen
                        AppInitialState.ServerSelection -> ServerSelectionNavigationScreen()
                    },
                )
            }
            PrimaryLoader(viewModel = viewModel)
            AlertHolder(viewModel = viewModel)
        }
    }
}

@Composable
private fun PrimaryLoader(viewModel: AppViewModel) {
    val primaryLoaderState = viewModel.primaryLoaderState.collectAsState()

    AnimatedVisibility(
        modifier = Modifier.fillMaxSize(),
        visible = primaryLoaderState.value,
        enter = fadeIn(),
        exit = fadeOut(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background.copy(alpha = 0.9f))
                .noRippleClickable(),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(36.dp),
                color = Bee1,
            )
        }
    }
}

@Composable
private fun AlertHolder(viewModel: AppViewModel) {
    val alertState = viewModel.alertState.collectAsState()

    LaunchedEffect(key1 = alertState.value) {
        if (alertState.value.alertVisible) {
            delay(ALERT_SHOW_DURATION.milliseconds)
            viewModel.hideAlert()
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        AnimatedVisibility(
            visible = alertState.value.alert != null && alertState.value.show,
            enter = expandVertically(expandFrom = Alignment.Top) + fadeIn(),
            exit = shrinkVertically(shrinkTowards = Alignment.Top) + fadeOut(),
        ) {
            Alert(
                title = alertState.value.alert?.titleRes
                    ?.let { stringResource(it) }
                    .orEmpty(),
                message = alertState.value.alert?.messageRes
                    ?.let { stringResource(it) }
                    .orEmpty(),
                onCloseAction = { viewModel.hideAlert() },
            )
        }
    }
}

@Composable
private fun AppNavigation(
    navigator: Navigator = koinInject(),
    navController: NavHostController,
    rootScreen: NavigationScreen,
) {
    NavigatorEffect(
        type = NavigatorType.Root,
        navigator = navigator,
        controller = navController,
    )

    NavHost(
        navController = navController,
        startDestination = rootScreen.route,
        enterTransition = { fadeIn(animationSpec = tween(TRANSITION_DURATION)) },
        exitTransition = { fadeOut(animationSpec = tween(TRANSITION_DURATION)) },
    ) {
        loginEntry()
        registerEntry()
        serverContentEntries()

        rootEntry()
        trackActionSheetEntry()
        albumActionSheetEntry()
        confirmDialogEntry()

        nowPlayingSheetEntries()
        playlistSheetEntries()
        serverSheetEntries()
    }
}
