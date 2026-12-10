package pw.vintr.music.app.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import pw.vintr.music.app.main.MainViewModel
import pw.vintr.music.core.navigation.di.navigationModule
import pw.vintr.music.ui.feature.actionSheet.album.AlbumActionViewModel
import pw.vintr.music.ui.feature.actionSheet.track.TrackActionViewModel
import pw.vintr.music.ui.feature.dialog.ConfirmViewModel
import pw.vintr.music.ui.feature.equalizer.EqualizerViewModel
import pw.vintr.music.ui.feature.login.LoginViewModel
import pw.vintr.music.ui.feature.menu.MenuViewModel
import pw.vintr.music.ui.feature.register.RegisterViewModel
import pw.vintr.music.ui.feature.root.RootViewModel
import pw.vintr.music.ui.feature.settings.SettingsViewModel

val presentationModule = module {
    includes(navigationModule)

    viewModel { MainViewModel(get(), get(), get(), get(), get(), get()) }
    viewModel { LoginViewModel(get(), get()) }
    viewModel { RegisterViewModel(get(), get()) }

    viewModel { RootViewModel(get()) }
    viewModel { MenuViewModel(get(), get(), get(), get()) }
    viewModel { SettingsViewModel(get()) }
    viewModel { EqualizerViewModel(get()) }
    viewModel { ConfirmViewModel() }

    viewModel { TrackActionViewModel(get()) }
    viewModel { AlbumActionViewModel() }
}