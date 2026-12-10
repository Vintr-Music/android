package pw.vintr.music.server.members.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import pw.vintr.music.server.members.presentation.viewmodel.ServerMemberListViewModel

internal val serverMembersModule = module {
    viewModel { params ->
        ServerMemberListViewModel(
            serverId = params.get(),
            getServerMemberListUseCase = get(),
        )
    }
}