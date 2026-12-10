package pw.vintr.music.server.common.di

import org.koin.dsl.module
import pw.vintr.music.server.accesscontrol.di.serverAccessControlModule
import pw.vintr.music.server.common.data.repository.ServerRepository
import pw.vintr.music.server.common.data.source.ServerRemoteDataSource
import pw.vintr.music.server.common.domain.usecase.accesscontrol.GetServerInviteListUseCase
import pw.vintr.music.server.common.domain.usecase.accesscontrol.GetServerMemberListUseCase
import pw.vintr.music.server.common.domain.usecase.connectnew.ConnectNewServerUseCase
import pw.vintr.music.server.common.domain.usecase.list.GetServerListUseCase
import pw.vintr.music.server.common.domain.usecase.selection.GetIsServerSelectedUseCase
import pw.vintr.music.server.common.domain.usecase.selection.GetSelectedServerUseCase
import pw.vintr.music.server.common.domain.usecase.selection.SelectServerUseCase
import pw.vintr.music.server.connectnew.di.connectNewServerModule
import pw.vintr.music.server.invite.di.serverInviteModule
import pw.vintr.music.server.members.di.serverMembersModule
import pw.vintr.music.server.selection.di.serverSelectionModule

val serverModule = module {
    single { ServerRemoteDataSource(get()) }
    single { ServerRepository(get(), get()) }

    single { GetSelectedServerUseCase(get(), get()) }
    single { GetIsServerSelectedUseCase(get()) }
    single { GetServerListUseCase(get(), get()) }
    single { SelectServerUseCase(get()) }
    single { ConnectNewServerUseCase(get()) }
    single { GetServerInviteListUseCase(get()) }
    single { GetServerMemberListUseCase(get()) }

    includes(
        serverSelectionModule,
        connectNewServerModule,
        serverAccessControlModule,
        serverInviteModule,
        serverMembersModule,
    )
}