package pw.vintr.music.root.presentation.ui

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import pw.vintr.music.albumdetails.presentation.navigation.albumDetailsEntry
import pw.vintr.music.artistdetails.presentation.navigation.artistDetailsEntries
import pw.vintr.music.artistlist.presentation.navigation.artistListEntry
import pw.vintr.music.core.audio.player.domain.model.state.PlayerStatusModel
import pw.vintr.music.core.navigation.navigator.Navigator
import pw.vintr.music.core.navigation.navigator.NavigatorAction
import pw.vintr.music.core.navigation.navigator.NavigatorEffect
import pw.vintr.music.core.navigation.navigator.NavigatorType
import pw.vintr.music.core.navigation.screen.Screen as NavigationScreen
import pw.vintr.music.core.ui.kit.navbar.AppNavBarItem
import pw.vintr.music.core.ui.kit.navbar.AppNavigationBar
import pw.vintr.music.core.ui.kit.sliding.BottomSheetScaffoldState
import pw.vintr.music.core.ui.kit.sliding.rememberBottomSheetScaffoldState
import pw.vintr.music.core.ui.tools.compose.PlatformBackHandler
import pw.vintr.music.core.ui.tools.compose.StatusBarEffect
import pw.vintr.music.core.ui.tools.compose.isDesktopPlatform
import pw.vintr.music.equalizer.presentation.navigation.equalizerEntry
import pw.vintr.music.favorite.albumfavoritelist.presentation.navigation.albumFavoriteListEntry
import pw.vintr.music.favorite.artistfavoritelist.presentation.navigation.artistFavoriteListEntry
import pw.vintr.music.home.presentation.navigation.homeEntry
import pw.vintr.music.library.presentation.navigation.libraryEntry
import pw.vintr.music.menu.presentation.navigation.menuEntry
import pw.vintr.music.playlist.common.presentation.navigation.playlistContentEntries
import pw.vintr.music.root.presentation.navigation.Tab
import pw.vintr.music.root.presentation.ui.component.DesktopNavigationRail
import pw.vintr.music.root.presentation.ui.component.DesktopNavigationRailItem
import pw.vintr.music.root.presentation.ui.component.DesktopNowPlayingBar
import pw.vintr.music.root.presentation.ui.component.DesktopRootLayout
import pw.vintr.music.root.presentation.ui.component.NowPlayingLayout
import pw.vintr.music.root.presentation.viewmodel.RootViewModel
import pw.vintr.music.search.presentation.navigation.searchEntry
import pw.vintr.music.settings.presentation.navigation.settingsEntry

private const val TRANSITION_DURATION = 300

@Composable
@OptIn(ExperimentalMaterialApi::class)
internal fun RootScreen(
    viewModel: RootViewModel = koinViewModel(),
) {
    StatusBarEffect()

    val navController = rememberNavController()
    val tabs = viewModel.bottomTabs.collectAsState()
    val playerState = viewModel.playerStateFlow.collectAsState()

    LaunchedEffect(key1 = true) {
        val navBackStackEntry = navController.currentBackStackEntry
        val currentDestination = navBackStackEntry?.destination

        currentDestination?.route?.let { viewModel.restoreNavigatorType(it) }
    }

    if (isDesktopPlatform) {
        DesktopRootScreen(
            viewModel = viewModel,
            navController = navController,
            tabs = tabs.value,
        )
    } else {
        val scaffoldState = rememberBottomSheetScaffoldState()

        NowPlayingLayout(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .fillMaxSize(),
            state = playerState.value,
            scaffoldState = scaffoldState,
            onControlClick = {
                viewModel.onNowPlayingControlClick(playerState.value)
            },
            onSeekToTrack = { index ->
                viewModel.seekToTrack(index)
            },
            content = { modifier ->
                RootTabHost(
                    modifier = modifier,
                    navController = navController,
                    tabs = tabs.value,
                    scaffoldState = scaffoldState,
                )
            },
            bottomNavigation = { modifier ->
                AppNavigationBar(modifier = modifier) {
                    val navBackStackEntry by navController.currentBackStackEntryAsState()
                    val currentDestination = navBackStackEntry?.destination

                    tabs.value.forEach { tab ->
                        val isSelected = currentDestination?.hierarchy
                            ?.any { it.route == tab.route } == true

                        AppNavBarItem(
                            selected = isSelected,
                            icon = tab.icon,
                            onClick = {
                                if (isSelected) {
                                    viewModel.backToTabStart(tab.navigatorType)
                                } else {
                                    navController.openTab(tab)
                                    viewModel.setNavigatorType(tab.navigatorType)
                                }
                            },
                        )
                    }
                }
            },
        )
    }
}

@Composable
@OptIn(ExperimentalMaterialApi::class)
private fun DesktopRootScreen(
    viewModel: RootViewModel,
    navController: androidx.navigation.NavHostController,
    tabs: List<Tab>,
) {
    val playerState by viewModel.playerStateFlow.collectAsState()
    val progressState by viewModel.playerProgressFlow.collectAsState()
    val volume by viewModel.volumeState.collectAsState()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    DesktopRootLayout(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.background)
            .fillMaxSize(),
        navigationRail = { hazeState ->
            DesktopNavigationRail(
                hazeState = hazeState,
                items = tabs.map { tab ->
                    val isSelected = currentDestination?.hierarchy
                        ?.any { it.route == tab.route } == true

                    DesktopNavigationRailItem(
                        selected = isSelected,
                        icon = tab.icon,
                        onClick = {
                            if (isSelected) {
                                viewModel.backToTabStart(tab.navigatorType)
                            } else {
                                navController.openTab(tab)
                                viewModel.setNavigatorType(tab.navigatorType)
                            }
                        },
                    )
                },
            )
        },
        nowPlayingBar = { hazeState ->
            DesktopNowPlayingBar(
                hazeState = hazeState,
                playerState = playerState,
                progress = progressState,
                volume = volume,
                onVolumeChange = viewModel::setVolume,
                onSeek = viewModel::onSeek,
                onSeekEnd = viewModel::onSeekEnd,
                onBackward = viewModel::backward,
                onChangePlayerState = {
                    when (playerState.status) {
                        PlayerStatusModel.IDLE,
                        PlayerStatusModel.LOADING,
                        PlayerStatusModel.PAUSED -> viewModel.resume()
                        PlayerStatusModel.PLAYING -> viewModel.pause()
                    }
                },
                onForward = viewModel::forward,
                onSetNextRepeatMode = viewModel::setNextRepeatMode,
                onSetNextShuffleMode = viewModel::setNextShuffleMode,
                onManageSessionClick = viewModel::openManageSession,
                onTrackActionClick = {
                    playerState.currentTrack?.let(viewModel::openTrackAction)
                },
                onArtworkClick = viewModel::openCurrentAlbum,
                onEqualizerClick = viewModel::openEqualizer,
            )
        },
        content = {
            RootTabHost(
                modifier = Modifier.fillMaxSize(),
                navController = navController,
                tabs = tabs,
                scaffoldState = null,
            )
        },
    )
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
private fun RootTabHost(
    modifier: Modifier,
    navController: androidx.navigation.NavHostController,
    tabs: List<Tab>,
    scaffoldState: BottomSheetScaffoldState?,
) {
    NavHost(
        modifier = modifier.fillMaxSize(),
        navController = navController,
        startDestination = Tab.Home.route,
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
    ) {
        tabs.forEach { tab ->
            composable(tab.route) {
                TabNavigation(
                    modifier = Modifier.fillMaxSize(),
                    rootScreen = tab.rootScreen,
                    navigatorType = tab.navigatorType,
                    scaffoldState = scaffoldState,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
private fun TabNavigation(
    modifier: Modifier = Modifier,
    rootScreen: NavigationScreen,
    navigatorType: NavigatorType,
    navigator: Navigator = koinInject(),
    scaffoldState: BottomSheetScaffoldState?,
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val finishApp = rememberFinishApp()
    val coroutineScope = rememberCoroutineScope()

    fun closeNowPlaying() {
        scaffoldState?.let { state ->
            coroutineScope.launch { state.bottomSheetState.collapse() }
        }
    }

    NavigatorEffect(
        type = navigatorType,
        navigator = navigator,
        controller = navController,
        onCustomCommand = { action ->
            if (action is NavigatorAction.CloseNowPlaying) {
                closeNowPlaying()
            }
        },
    )

    PlatformBackHandler(enabled = navBackStackEntry?.destination?.route == rootScreen.route) {
        finishApp()
    }

    NavHost(
        modifier = modifier,
        navController = navController,
        startDestination = rootScreen.route,
        enterTransition = { fadeIn(animationSpec = tween(TRANSITION_DURATION)) },
        exitTransition = { fadeOut(animationSpec = tween(TRANSITION_DURATION)) },
    ) {
        homeEntry()
        searchEntry()
        libraryEntry()
        menuEntry()
        settingsEntry()
        equalizerEntry()
        albumDetailsEntry()
        artistDetailsEntries()
        artistListEntry()
        playlistContentEntries()
        artistFavoriteListEntry()
        albumFavoriteListEntry()
    }

    val nowPlayingExpanded = scaffoldState?.bottomSheetState?.isExpanded == true
    PlatformBackHandler(enabled = nowPlayingExpanded) {
        closeNowPlaying()
    }
}

private fun NavController.openTab(tab: Tab) {
    navigate(tab.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }

        launchSingleTop = true
        restoreState = true
    }
}
