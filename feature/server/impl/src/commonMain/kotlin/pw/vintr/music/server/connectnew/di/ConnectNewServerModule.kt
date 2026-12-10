package pw.vintr.music.server.connectnew.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import pw.vintr.music.server.connectnew.presentation.viewmodel.ConnectNewServerViewModel

internal val connectNewServerModule = module {
    viewModel { ConnectNewServerViewModel(get(), get()) }
}