package pw.vintr.music.nowplaying.common.di

import org.koin.dsl.module
import pw.vintr.music.nowplaying.managesession.di.manageSessionModule
import pw.vintr.music.nowplaying.player.di.playerModule

val nowPlayingModule = module {
    includes(
        playerModule,
        manageSessionModule,
    )
}