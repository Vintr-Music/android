package pw.vintr.music.confirmdialog

import pw.vintr.music.core.navigation.navResult.ResultListenerHandler

interface ConfirmDialogLauncher {

    suspend fun openLogoutConfirmDialog(onLogout: () -> Unit): ResultListenerHandler

    suspend fun openSpeakerPlayConfirmDialog(onPlay: () -> Unit): ResultListenerHandler
}
