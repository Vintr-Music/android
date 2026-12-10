package pw.vintr.music.app.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import pw.vintr.music.BuildConfig
import pw.vintr.music.app.main.MainViewModel
import pw.vintr.music.core.navigation.di.navigationModule
import pw.vintr.music.menu.AppVersion
import pw.vintr.music.ui.feature.dialog.ConfirmViewModel
import pw.vintr.music.ui.feature.login.LoginViewModel
import pw.vintr.music.ui.feature.register.RegisterViewModel
import pw.vintr.music.ui.feature.root.RootViewModel

val presentationModule = module {
    includes(navigationModule)

    single { AppVersion(BuildConfig.VERSION_NAME) }

    viewModel { MainViewModel(get(), get(), get(), get(), get(), get()) }
    viewModel { LoginViewModel(get(), get()) }
    viewModel { RegisterViewModel(get(), get()) }

    viewModel { RootViewModel(get()) }
    viewModel { ConfirmViewModel() }
}