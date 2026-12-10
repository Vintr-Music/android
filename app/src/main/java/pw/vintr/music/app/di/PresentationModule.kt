package pw.vintr.music.app.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import pw.vintr.music.app.main.MainViewModel
import pw.vintr.music.core.navigation.di.navigationModule
import pw.vintr.music.ui.feature.actionSheet.album.AlbumActionViewModel
import pw.vintr.music.ui.feature.actionSheet.track.TrackActionViewModel
import pw.vintr.music.ui.feature.dialog.ConfirmViewModel
import pw.vintr.music.ui.feature.equalizer.EqualizerViewModel
import pw.vintr.music.ui.feature.login.LoginViewModel
import pw.vintr.music.ui.feature.menu.MenuViewModel
import pw.vintr.music.ui.feature.register.RegisterViewModel
import pw.vintr.music.ui.feature.root.RootViewModel
import pw.vintr.music.ui.feature.server.accessControl.ServerAccessControlViewModel
import pw.vintr.music.ui.feature.server.accessControl.invite.ServerInviteListViewModel
import pw.vintr.music.ui.feature.server.accessControl.invite.details.ServerInviteDetailsViewModel
import pw.vintr.music.ui.feature.server.accessControl.members.ServerMemberListViewModel
import pw.vintr.music.ui.feature.server.selection.ServerSelectionViewModel
import pw.vintr.music.ui.feature.server.selection.connectNew.ConnectNewServerViewModel
import pw.vintr.music.ui.feature.settings.SettingsViewModel

val presentationModule = module {
    includes(navigationModule)

    viewModel { MainViewModel(get(), get(), get(), get(), get(), get()) }
    viewModel { LoginViewModel(get(), get()) }
    viewModel { RegisterViewModel(get(), get()) }

    viewModel { ServerSelectionViewModel(get(), get(), get(), get()) }
    viewModel { ConnectNewServerViewModel(get(), get()) }
    viewModel { ServerAccessControlViewModel() }
    viewModel { params ->
        ServerInviteListViewModel(
            serverId = params.get(),
            getServerInviteListUseCase = get()
        )
    }
    viewModel { params ->
        ServerInviteDetailsViewModel(
            invite = params.get(),
            getServerInviteQRUseCase = get()
        )
    }
    viewModel { params ->
        ServerMemberListViewModel(
            serverId = params.get(),
            getServerMemberListUseCase = get()
        )
    }

    viewModel { RootViewModel(get()) }
    viewModel { MenuViewModel(get(), get(), get(), get()) }
    viewModel { SettingsViewModel(get()) }
    viewModel { EqualizerViewModel(get()) }
    viewModel { ConfirmViewModel() }

    viewModel { TrackActionViewModel(get()) }
    viewModel { AlbumActionViewModel() }
}
