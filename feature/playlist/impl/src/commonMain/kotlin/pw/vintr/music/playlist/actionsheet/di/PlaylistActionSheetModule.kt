package pw.vintr.music.playlist.actionsheet.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import pw.vintr.music.playlist.actionsheet.presentation.viewmodel.PlaylistActionViewModel

internal val playlistActionSheetModule = module {
    viewModel { PlaylistActionViewModel() }
}
