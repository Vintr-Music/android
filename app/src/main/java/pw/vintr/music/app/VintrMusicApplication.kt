package pw.vintr.music.app

import android.app.Application
import io.appmetrica.analytics.AppMetrica
import io.appmetrica.analytics.AppMetricaConfig
import pw.vintr.music.BuildConfig
import pw.vintr.music.app.di.audioAppModule

class VintrMusicApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        AppInitializer.initialize(
            application = this,
            appVersionName = BuildConfig.VERSION_NAME,
            extraModules = listOf(audioAppModule),
        )

        if (!BuildConfig.DEBUG) {
            AppMetrica.activate(
                this,
                AppMetricaConfig
                    .newConfigBuilder(BuildConfig.METRICA_API_KEY)
                    .build(),
            )
        }
    }
}
