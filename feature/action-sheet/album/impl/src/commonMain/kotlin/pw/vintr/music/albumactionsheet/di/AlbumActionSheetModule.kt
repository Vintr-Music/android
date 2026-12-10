package pw.vintr.music.albumactionsheet.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import pw.vintr.music.albumactionsheet.presentation.viewmodel.AlbumActionViewModel

val albumActionSheetModule = module {
    viewModel { AlbumActionViewModel() }
}
