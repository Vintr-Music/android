package pw.vintr.music.menu.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import pw.vintr.music.menu.presentation.viewmodel.MenuViewModel

val menuModule = module {
    viewModel { MenuViewModel(get(), get(), get(), get(), get(), get()) }
}
