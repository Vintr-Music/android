package pw.vintr.music.nowplaying.common.presentation.navigation

import androidx.navigation.NavGraphBuilder
import pw.vintr.music.nowplaying.managesession.presentation.navigation.manageSessionEntry

fun NavGraphBuilder.nowPlayingSheetEntries() {
    manageSessionEntry()
}