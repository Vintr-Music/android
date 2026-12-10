package pw.vintr.music.server.invite.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import pw.vintr.music.server.invite.domain.usecase.GetServerInviteQRUseCase
import pw.vintr.music.server.invite.presentation.viewmodel.ServerInviteDetailsViewModel
import pw.vintr.music.server.invite.presentation.viewmodel.ServerInviteListViewModel

internal val serverInviteModule = module {
    single { GetServerInviteQRUseCase() }
    viewModel { params ->
        ServerInviteListViewModel(
            serverId = params.get(),
            getServerInviteListUseCase = get(),
        )
    }
    viewModel { params ->
        ServerInviteDetailsViewModel(
            invite = params.get(),
            getServerInviteQRUseCase = get(),
        )
    }
}
