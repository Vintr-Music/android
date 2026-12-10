package pw.vintr.music.app.di

import org.koin.core.module.Module
import pw.vintr.music.albumactionsheet.di.albumActionSheetModule
import pw.vintr.music.albumdetails.di.albumDetailsModule
import pw.vintr.music.artistdetails.di.artistDetailsModule
import pw.vintr.music.artistlist.di.artistListModule
import pw.vintr.music.confirmdialog.di.confirmDialogModule
import pw.vintr.music.equalizer.di.equalizerModule
import pw.vintr.music.favorite.albumfavoritelist.di.albumFavoriteListModule
import pw.vintr.music.favorite.artistfavoritelist.di.artistFavoriteListModule
import pw.vintr.music.home.di.homeModule
import pw.vintr.music.library.di.libraryModule
import pw.vintr.music.login.di.loginModule
import pw.vintr.music.menu.di.menuModule
import pw.vintr.music.nowplaying.common.di.nowPlayingModule
import pw.vintr.music.playlist.common.di.playlistModule
import pw.vintr.music.register.di.registerModule
import pw.vintr.music.root.di.rootModule
import pw.vintr.music.search.di.searchModule
import pw.vintr.music.server.common.di.serverModule
import pw.vintr.music.settings.di.settingsModule
import pw.vintr.music.trackactionsheet.di.trackActionSheetModule

val commonAppModules: List<Module> = listOf(
    dataModule,
    domainModule,
    presentationModule,
    homeModule,
    searchModule,
    libraryModule,
    playlistModule,
    serverModule,
    nowPlayingModule,
    artistListModule,
    albumDetailsModule,
    artistDetailsModule,
    albumFavoriteListModule,
    artistFavoriteListModule,
    trackActionSheetModule,
    albumActionSheetModule,
    menuModule,
    settingsModule,
    equalizerModule,
    confirmDialogModule,
    rootModule,
    loginModule,
    registerModule,
)

expect val platformModules: List<Module>
