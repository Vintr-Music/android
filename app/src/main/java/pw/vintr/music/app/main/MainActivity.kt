package pw.vintr.music.app.main

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import androidx.core.view.WindowCompat
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import kotlinx.coroutines.delay
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.compose.koinInject
import pw.vintr.music.core.navigation.bottomSheet.ModalBottomSheetLayout
import pw.vintr.music.core.navigation.navigator.Navigator
import pw.vintr.music.core.navigation.navigator.NavigatorEffect
import pw.vintr.music.core.navigation.navigator.NavigatorType
import pw.vintr.music.core.navigation.screen.Screen as NavigationScreen
import pw.vintr.music.core.navigation.navArgs.getBooleanArg
import pw.vintr.music.core.navigation.navArgs.getRequiredArg
import pw.vintr.music.core.navigation.navArgs.getRequiredArgList
import pw.vintr.music.core.navigation.navArgs.getStringArg
import pw.vintr.music.core.navigation.navArgs.serializable.serializableListNavType
import pw.vintr.music.core.navigation.navArgs.serializable.serializableNavType
import pw.vintr.music.core.navigation.navGraph.bottomSheet
import pw.vintr.music.core.navigation.navGraph.extendedDialog
import pw.vintr.music.core.navigation.bottomSheet.rememberBottomSheetNavigator
import pw.vintr.music.core.ui.kit.alert.Alert
import pw.vintr.music.core.ui.theme.Bee1
import pw.vintr.music.core.ui.theme.VintrMusicTheme
import pw.vintr.music.core.domain.library.model.track.TrackModel
import pw.vintr.music.domain.server.model.ServerInviteModel
import pw.vintr.music.core.ui.tools.extension.Empty
import pw.vintr.music.core.ui.tools.extension.noRippleClickable
import pw.vintr.music.ui.feature.actionSheet.album.AlbumActionSheet
import pw.vintr.music.ui.feature.actionSheet.album.entity.AlbumActionSheetInfo
import pw.vintr.music.ui.feature.actionSheet.playlist.PlaylistActionSheet
import pw.vintr.music.ui.feature.actionSheet.playlist.entity.PlaylistActionSheetInfo
import pw.vintr.music.ui.feature.actionSheet.track.TrackActionSheet
import pw.vintr.music.trackactionsheet.domain.model.TrackAction
import pw.vintr.music.trackactionsheet.presentation.navigation.TrackActionNavigationScreen
import pw.vintr.music.ui.feature.dialog.ConfirmDialog
import pw.vintr.music.ui.feature.dialog.entity.ConfirmDialogData
import pw.vintr.music.ui.feature.library.playlist.addTrack.PlaylistAddTrackScreen
import pw.vintr.music.ui.feature.library.playlist.create.PlaylistCreateScreen
import pw.vintr.music.ui.feature.library.playlist.edit.PlaylistEditScreen
import pw.vintr.music.ui.feature.login.LoginScreen
import pw.vintr.music.ui.feature.nowPlaying.manageSession.ManageSessionScreen
import pw.vintr.music.ui.feature.register.RegisterScreen
import pw.vintr.music.ui.feature.root.RootScreen
import pw.vintr.music.ui.feature.server.accessControl.ServerAccessControlScreen
import pw.vintr.music.ui.feature.server.accessControl.invite.details.ServerInviteDetailsBottomSheet
import pw.vintr.music.ui.feature.server.selection.ServerSelectionScreen
import pw.vintr.music.ui.feature.server.selection.connectNew.ConnectNewServerScreen
import pw.vintr.music.ui.navigation.Screen
import kotlin.time.Duration.Companion.milliseconds

private const val TRANSITION_DURATION = 300

private const val ALERT_SHOW_DURATION = 2500L

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModel()

    @OptIn(ExperimentalPermissionsApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContent {
            val initialState = viewModel.initialState.collectAsState()

            val bottomSheetNavigator = rememberBottomSheetNavigator(skipHalfExpanded = true)
            val navController = rememberNavController(bottomSheetNavigator)

            val audioRecordPermissionState = rememberPermissionState(
                permission = android.Manifest.permission.RECORD_AUDIO
            )

            LaunchedEffect(Unit) {
                audioRecordPermissionState.launchPermissionRequest()
            }
            LaunchedEffect(audioRecordPermissionState.status.isGranted) {
                viewModel.setAudioPermissionGranted(audioRecordPermissionState.status.isGranted)
            }

            CompositionLocalProvider(LocalActivity provides this) {
                VintrMusicTheme {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        ModalBottomSheetLayout(
                            bottomSheetNavigator = bottomSheetNavigator,
                            sheetContentColor = Color.Transparent,
                            sheetBackgroundColor = Color.Transparent,
                            scrimColor = MaterialTheme.colorScheme.background
                                .copy(alpha = 0.9f),
                            sheetElevation = 0.dp
                        ) {
                            Navigation(
                                navController = navController,
                                rootScreen = when (initialState.value) {
                                    AppInitialState.Authorized -> Screen.Root
                                    AppInitialState.Login -> Screen.Login
                                    AppInitialState.ServerSelection -> Screen.SelectServer()
                                }
                            )
                        }
                        PrimaryLoader()
                        AlertHolder()
                    }
                }
            }
        }
    }

    @Composable
    private fun PrimaryLoader() {
        val primaryLoaderState = viewModel.primaryLoaderState.collectAsState()

        AnimatedVisibility(
            modifier = Modifier
                .fillMaxSize(),
            visible = primaryLoaderState.value,
            enter = fadeIn(),
            exit = fadeOut()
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
    private fun AlertHolder() {
        val alertState = viewModel.alertState.collectAsState()

        LaunchedEffect(key1 = alertState.value) {
            if (alertState.value.alertVisible) {
                delay(ALERT_SHOW_DURATION.milliseconds)
                viewModel.hideAlert()
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            AnimatedVisibility(
                visible = alertState.value.alert != null && alertState.value.show,
                enter = expandVertically(expandFrom = Alignment.Top) + fadeIn(),
                exit =  shrinkVertically(shrinkTowards = Alignment.Top) + fadeOut()
            ) {
                Alert(
                    title = alertState.value.alert?.titleRes
                        ?.let { stringResource(it) }
                        .orEmpty(),
                    message = alertState.value.alert?.messageRes
                        ?.let { stringResource(it) }
                        .orEmpty(),
                    onCloseAction = { viewModel.hideAlert() }
                )
            }
        }
    }
}

@Composable
fun Navigation(
    navigator: Navigator = koinInject(),
    navController: NavHostController,
    rootScreen: NavigationScreen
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
        exitTransition = { fadeOut(animationSpec = tween(TRANSITION_DURATION)) }
    ) {
        // Login flow
        composable(Screen.Login.route) { LoginScreen() }
        composable(Screen.Register.route) { RegisterScreen() }
        composable(
            Screen.SelectServer.routeTemplate,
            arguments = listOf(
                navArgument(Screen.SelectServer.ARG_IS_INITIALIZE_MODE) { defaultValue = true }
            )
        ) {
            val isInitializeMode = it.arguments.getBooleanArg(
                Screen.SelectServer.ARG_IS_INITIALIZE_MODE,
                default = true
            )

            ServerSelectionScreen(isInitializeMode = isInitializeMode)
        }

        // Server flow
        composable(Screen.ConnectNewServer.route) { ConnectNewServerScreen() }
        composable(
            Screen.ServerAccessControl.routeTemplate,
            arguments = listOf(
                navArgument(Screen.ServerAccessControl.ARG_KEY_SERVER_ID) {
                    defaultValue = String.Empty
                }
            )
        ) {
            val serverId = it.arguments.getStringArg(Screen.ServerAccessControl.ARG_KEY_SERVER_ID)

            ServerAccessControlScreen(serverId = serverId)
        }
        bottomSheet(
            Screen.ServerInviteDetails.routeTemplate,
            arguments = listOf(
                navArgument(Screen.ServerInviteDetails.ARG_KEY_SERVER_INVITE) {
                    type = serializableNavType<ServerInviteModel>()
                }
            )
        ) {
            BackHandler { navController.navigateUp() }

            val invite = it.arguments.getRequiredArg<ServerInviteModel>(
                Screen.ServerInviteDetails.ARG_KEY_SERVER_INVITE,
            )
            ServerInviteDetailsBottomSheet(invite = invite)
        }

        // Root, bottom sheets, dialogs
        composable(Screen.Root.route) { RootScreen() }
        bottomSheet(
            TrackActionNavigationScreen.routeTemplate,
            arguments = listOf(
                navArgument(TrackActionNavigationScreen.ARG_KEY_TRACK) {
                    type = serializableNavType<TrackModel>()
                },
                navArgument(TrackActionNavigationScreen.ARG_KEY_ACTIONS) {
                    type = serializableListNavType<TrackAction>()
                }
            )
        ) {
            BackHandler { navController.navigateUp() }

            val trackModel = it.arguments.getRequiredArg<TrackModel>(
                TrackActionNavigationScreen.ARG_KEY_TRACK
            )
            val allowedOptions = it.arguments.getRequiredArgList<TrackAction>(
                TrackActionNavigationScreen.ARG_KEY_ACTIONS
            )
            TrackActionSheet(
                trackModel = trackModel,
                allowedActions = allowedOptions
            )
        }

        bottomSheet(
            Screen.AlbumActionSheet.routeTemplate,
            arguments = listOf(
                navArgument(Screen.AlbumActionSheet.ARG_KEY_SHEET_INFO) {
                    type = serializableNavType<AlbumActionSheetInfo>()
                },
            )
        ) {
            BackHandler { navController.navigateUp() }

            val actionSheetInfo = it.arguments.getRequiredArg<AlbumActionSheetInfo>(
                Screen.AlbumActionSheet.ARG_KEY_SHEET_INFO
            )
            AlbumActionSheet(actionSheetInfo)
        }

        bottomSheet(
            Screen.PlaylistActionSheet.routeTemplate,
            arguments = listOf(
                navArgument(Screen.PlaylistActionSheet.ARG_KEY_SHEET_INFO) {
                    type = serializableNavType<PlaylistActionSheetInfo>()
                },
            )
        ) {
            BackHandler { navController.navigateUp() }

            val actionSheetInfo = it.arguments.getRequiredArg<PlaylistActionSheetInfo>(
                Screen.PlaylistActionSheet.ARG_KEY_SHEET_INFO
            )
            PlaylistActionSheet(actionSheetInfo)
        }

        extendedDialog(
            route = Screen.ConfirmDialog.routeTemplate,
            arguments = listOf(
                navArgument(Screen.ConfirmDialog.ARG_KEY_DATA) {
                    type = serializableNavType<ConfirmDialogData>()
                },
            )
        ) {
            val dialogData = it.arguments.getRequiredArg<ConfirmDialogData>(
                Screen.ConfirmDialog.ARG_KEY_DATA
            )
            ConfirmDialog(data = dialogData)
        }

        // Session management
        bottomSheet(Screen.ManageSession.route) {
            BackHandler { navController.navigateUp() }
            ManageSessionScreen()
        }

        // Playlist actions
        bottomSheet(Screen.PlaylistCreate.route) {
            BackHandler { navController.navigateUp() }
            PlaylistCreateScreen()
        }

        bottomSheet(
            Screen.PlaylistAddTrack.routeTemplate,
            arguments = listOf(
                navArgument(Screen.PlaylistAddTrack.ARG_KEY_TRACK_ID) {
                    defaultValue = String.Empty
                }
            )
        ) {
            BackHandler { navController.navigateUp() }
            val trackId = it.arguments.getStringArg(Screen.PlaylistAddTrack.ARG_KEY_TRACK_ID)

            PlaylistAddTrackScreen(trackId)
        }

        bottomSheet(
            Screen.PlaylistEdit.routeTemplate,
            arguments = listOf(
                navArgument(Screen.PlaylistEdit.ARG_KEY_PLAYLIST_ID) {
                    defaultValue = String.Empty
                }
            )
        ) {
            BackHandler { navController.navigateUp() }
            val playlistId = it.arguments.getStringArg(Screen.PlaylistEdit.ARG_KEY_PLAYLIST_ID)

            PlaylistEditScreen(playlistId)
        }
    }
}
