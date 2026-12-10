package pw.vintr.music.nowplaying.managesession.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import pw.vintr.music.nowplaying.managesession.presentation.viewmodel.ManageSessionViewModel

internal val manageSessionModule = module {
    viewModel { ManageSessionViewModel(get()) }
}