package pw.vintr.music.confirmdialog.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import pw.vintr.music.confirmdialog.ConfirmDialogLauncher
import pw.vintr.music.confirmdialog.ConfirmDialogLauncherImpl
import pw.vintr.music.confirmdialog.presentation.viewmodel.ConfirmViewModel

val confirmDialogModule = module {
    factory<ConfirmDialogLauncher> { ConfirmDialogLauncherImpl(get()) }
    viewModel { ConfirmViewModel() }
}
