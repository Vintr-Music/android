package pw.vintr.music.root.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import pw.vintr.music.root.presentation.viewmodel.RootViewModel

val rootModule = module {
    viewModel { RootViewModel(get()) }
}
