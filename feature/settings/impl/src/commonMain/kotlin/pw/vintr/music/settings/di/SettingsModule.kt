package pw.vintr.music.settings.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import pw.vintr.music.settings.presentation.viewmodel.SettingsViewModel

val settingsModule = module {
    viewModel { SettingsViewModel(get()) }
}
