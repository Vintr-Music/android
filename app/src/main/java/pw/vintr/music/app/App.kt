package pw.vintr.music.app

import android.app.Application
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import coil3.request.CachePolicy
import coil3.request.crossfade
import coil3.util.DebugLogger
import io.appmetrica.analytics.AppMetrica
import io.appmetrica.analytics.AppMetricaConfig
import okhttp3.OkHttpClient
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.component.KoinComponent
import org.koin.core.context.GlobalContext
import pw.vintr.music.BuildConfig
import pw.vintr.music.app.di.audioAppModule
import pw.vintr.music.app.di.dataModule
import pw.vintr.music.app.di.domainModule
import pw.vintr.music.app.di.presentationModule
import pw.vintr.music.albumdetails.di.albumDetailsModule
import pw.vintr.music.artistdetails.di.artistDetailsModule
import pw.vintr.music.artistlist.di.artistListModule
import pw.vintr.music.albumactionsheet.di.albumActionSheetModule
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
import pw.vintr.music.server.common.di.serverModule
import pw.vintr.music.search.di.searchModule
import pw.vintr.music.settings.di.settingsModule
import pw.vintr.music.trackactionsheet.di.trackActionSheetModule

class App : Application(), SingletonImageLoader.Factory, KoinComponent {

    override fun onCreate() {
        super.onCreate()

        // DI start
        GlobalContext.startKoin {
            androidLogger()
            androidContext(this@App)
            modules(
                listOf(
                    dataModule,
                    domainModule,
                    presentationModule,
                    audioAppModule,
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
            )
        }

        // App Metrica activate
        if (!BuildConfig.DEBUG) {
            AppMetrica.activate(
                this,
                AppMetricaConfig
                    .newConfigBuilder(BuildConfig.METRICA_API_KEY)
                    .build()
            )
        }
    }

    override fun newImageLoader(context: PlatformContext): ImageLoader {
        val okHttpClient: OkHttpClient = getKoin().get<OkHttpClient>()

        return ImageLoader.Builder(applicationContext)
            .logger(DebugLogger())
            .components { add(OkHttpNetworkFetcherFactory(callFactory = { okHttpClient })) }
            .crossfade(enable = true)
            .networkCachePolicy(CachePolicy.ENABLED)
            .build()
    }
}
