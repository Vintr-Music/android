package pw.vintr.music.playlist.common.presentation.navigation

import androidx.navigation.NavGraphBuilder
import pw.vintr.music.playlist.actionsheet.presentation.navigation.playlistActionSheetEntry
import pw.vintr.music.playlist.addtrack.presentation.navigation.playlistAddTrackEntry
import pw.vintr.music.playlist.create.presentation.navigation.playlistCreateEntry
import pw.vintr.music.playlist.details.presentation.navigation.playlistDetailsEntry
import pw.vintr.music.playlist.edit.presentation.navigation.playlistEditEntry
import pw.vintr.music.playlist.list.presentation.navigation.playlistListEntry

/**
 * Registers every playlist subfeature.
 * Prefer this when the NavHost has both composable and bottom-sheet support.
 */
fun NavGraphBuilder.playlistEntries() {
    playlistContentEntries()
    playlistSheetEntries()
}

/** List + details for the tab/content NavHost. */
fun NavGraphBuilder.playlistContentEntries() {
    playlistListEntry()
    playlistDetailsEntry()
}

/** Create / edit / addtrack / actionsheet for the root BottomSheetNavigator. */
fun NavGraphBuilder.playlistSheetEntries() {
    playlistCreateEntry()
    playlistEditEntry()
    playlistAddTrackEntry()
    playlistActionSheetEntry()
}
