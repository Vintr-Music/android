package pw.vintr.music.app.di

import android.app.PendingIntent
import android.content.Intent
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import pw.vintr.music.R
import pw.vintr.music.app.main.MainActivity
import pw.vintr.music.core.audio.player.service.MediaSessionConfig
import pw.vintr.music.core.audio.player.service.VintrMusicService

val audioAppModule = module {
    single {
        val context = androidContext()
        MediaSessionConfig(
            notificationIconResId = R.drawable.ic_media_notification,
            sessionActivityPendingIntent = PendingIntent.getActivity(
                context,
                VintrMusicService.OPEN_APP_REQUEST_CODE,
                Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            ),
        )
    }
}
