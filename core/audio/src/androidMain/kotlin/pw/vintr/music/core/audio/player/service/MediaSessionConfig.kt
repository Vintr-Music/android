package pw.vintr.music.core.audio.player.service

import android.app.PendingIntent

data class MediaSessionConfig(
    val notificationIconResId: Int,
    val sessionActivityPendingIntent: PendingIntent,
)