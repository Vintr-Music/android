package pw.vintr.music.trackactionsheet.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import pw.vintr.music.trackactionsheet.presentation.viewmodel.TrackActionViewModel

val trackActionSheetModule = module {
    viewModel { TrackActionViewModel(get()) }
}
