package pw.vintr.music.app

import android.app.Application
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import coil3.request.CachePolicy
import coil3.request.crossfade
import coil3.util.DebugLogger
import okhttp3.OkHttpClient
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.GlobalContext
import org.koin.core.context.startKoin
import org.koin.core.module.Module

actual object AppInitializer {

    private lateinit var application: Application

    fun initialize(
        application: Application,
        appVersionName: String,
        extraModules: List<Module> = emptyList(),
    ) {
        this.application = application
        initialize(appVersionName = appVersionName, extraModules = extraModules)
    }

    actual fun initialize(
        appVersionName: String,
        extraModules: List<Module>,
    ) {
        startKoin {
            androidLogger()
            androidContext(application)
            modules(createAppModules(appVersionName, extraModules))
        }
        initImageLoader()
    }
}

private fun initImageLoader() {
    SingletonImageLoader.setSafe { context ->
        val okHttpClient = GlobalContext.get().get<OkHttpClient>()

        ImageLoader.Builder(context)
            .logger(DebugLogger())
            .components { add(OkHttpNetworkFetcherFactory(callFactory = { okHttpClient })) }
            .crossfade(enable = true)
            .networkCachePolicy(CachePolicy.ENABLED)
            .build()
    }
}
