package pw.vintr.music.server.common.presentation.navigation

import androidx.navigation.NavGraphBuilder
import pw.vintr.music.server.accesscontrol.presentation.navigation.serverAccessControlEntry
import pw.vintr.music.server.connectnew.presentation.navigation.connectNewServerEntry
import pw.vintr.music.server.invite.presentation.navigation.serverInviteDetailsEntry
import pw.vintr.music.server.selection.presentation.navigation.serverSelectionEntry

fun NavGraphBuilder.serverEntries() {
    serverContentEntries()
    serverSheetEntries()
}

fun NavGraphBuilder.serverContentEntries() {
    serverSelectionEntry()
    connectNewServerEntry()
    serverAccessControlEntry()
}

fun NavGraphBuilder.serverSheetEntries() {
    serverInviteDetailsEntry()
}