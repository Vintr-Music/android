package pw.vintr.music.playlist.common.di

import org.koin.dsl.module
import pw.vintr.music.core.domain.di.interactor
import pw.vintr.music.playlist.actionsheet.di.playlistActionSheetModule
import pw.vintr.music.playlist.addtrack.di.playlistAddTrackModule
import pw.vintr.music.playlist.common.data.repository.PlaylistRepository
import pw.vintr.music.playlist.common.data.source.PlaylistRemoteDataSource
import pw.vintr.music.playlist.common.domain.interactor.PlaylistInteractor
import pw.vintr.music.playlist.common.domain.usecase.ValidatePlaylistDescriptionUseCase
import pw.vintr.music.playlist.common.domain.usecase.ValidatePlaylistNameUseCase
import pw.vintr.music.playlist.create.di.playlistCreateModule
import pw.vintr.music.playlist.details.di.playlistDetailsModule
import pw.vintr.music.playlist.edit.di.playlistEditModule
import pw.vintr.music.playlist.list.di.playlistListModule

val playlistModule = module {
    single { PlaylistRemoteDataSource(get()) }
    single { PlaylistRepository(get()) }
    single { ValidatePlaylistNameUseCase() }
    single { ValidatePlaylistDescriptionUseCase() }
    interactor { PlaylistInteractor(get()) }

    includes(
        playlistListModule,
        playlistDetailsModule,
        playlistCreateModule,
        playlistEditModule,
        playlistAddTrackModule,
        playlistActionSheetModule,
    )
}
