package pw.vintr.music.app

import org.koin.core.module.Module
import org.koin.dsl.module
import pw.vintr.music.app.di.commonAppModules
import pw.vintr.music.app.di.platformModules
import pw.vintr.music.menu.AppVersion

expect object AppInitializer {
    fun initialize(
        appVersionName: String,
        extraModules: List<Module> = emptyList(),
    )
}

internal fun createAppModules(
    appVersionName: String,
    extraModules: List<Module>,
): List<Module> =
    commonAppModules +
        platformModules +
        extraModules +
        module { single { AppVersion(appVersionName) } }
