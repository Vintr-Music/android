package pw.vintr.music.server.accesscontrol.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import pw.vintr.music.server.accesscontrol.presentation.viewmodel.ServerAccessControlViewModel

internal val serverAccessControlModule = module {
    viewModel { ServerAccessControlViewModel() }
}