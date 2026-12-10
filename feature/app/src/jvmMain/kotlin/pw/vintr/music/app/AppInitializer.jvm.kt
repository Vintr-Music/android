package pw.vintr.music.app

import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.network.ktor3.KtorNetworkFetcherFactory
import coil3.request.CachePolicy
import coil3.request.crossfade
import coil3.util.DebugLogger
import org.koin.core.context.startKoin
import org.koin.core.module.Module

actual object AppInitializer {

    actual fun initialize(
        appVersionName: String,
        extraModules: List<Module>,
    ) {
        startKoin {
            modules(createAppModules(appVersionName, extraModules))
        }
        initImageLoader()
    }
}

private fun initImageLoader() {
    SingletonImageLoader.setSafe { context ->
        ImageLoader.Builder(context)
            .logger(DebugLogger())
            .components { add(KtorNetworkFetcherFactory()) }
            .crossfade(enable = true)
            .networkCachePolicy(CachePolicy.ENABLED)
            .build()
    }
}
