package pw.vintr.music.server.selection.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import pw.vintr.music.server.selection.presentation.viewmodel.ServerSelectionViewModel

internal val serverSelectionModule = module {
    viewModel {
        ServerSelectionViewModel(
            getServerListUseCase = get(),
            getSelectedServerUseCase = get(),
            selectServerUseCase = get(),
            playerInteractor = get(),
        )
    }
}