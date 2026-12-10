package pw.vintr.music.app.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import pw.vintr.music.app.presentation.AppViewModel
import pw.vintr.music.core.navigation.di.navigationModule

val presentationModule = module {
    includes(navigationModule)

    viewModel { AppViewModel(get(), get(), get(), get(), get(), get(), get()) }
}
