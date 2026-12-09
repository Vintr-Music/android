package pw.vintr.music.core.data.di

import org.koin.dsl.module
import pw.vintr.music.core.data.preferences.KeyValuePreferences
import pw.vintr.music.core.data.preferences.SharedPreferencesKeyValue
import pw.vintr.music.core.data.server.source.ServerPreferencesDataSource
import pw.vintr.music.core.data.library.repository.AlbumRepositoryImpl
import pw.vintr.music.core.data.library.repository.ArtistRepositoryImpl
import pw.vintr.music.core.data.library.repository.SearchRepositoryImpl
import pw.vintr.music.core.data.library.repository.TrackRepositoryImpl
import pw.vintr.music.core.data.library.source.AlbumRemoteDataSource
import pw.vintr.music.core.data.library.source.ArtistRemoteDataSource
import pw.vintr.music.core.data.library.source.SearchRemoteDataSource
import pw.vintr.music.core.data.library.source.TrackRemoteDataSource
import pw.vintr.music.core.data.settings.repository.SettingsRepositoryImpl
import pw.vintr.music.core.data.settings.source.SettingsPreferencesDataSource
import pw.vintr.music.core.data.user.repository.UserRepositoryImpl
import pw.vintr.music.core.data.user.source.UserPreferencesDataSource
import pw.vintr.music.core.data.user.source.UserRemoteDataSource
import pw.vintr.music.core.domain.library.repository.AlbumRepository
import pw.vintr.music.core.domain.library.repository.ArtistRepository
import pw.vintr.music.core.domain.library.repository.SearchRepository
import pw.vintr.music.core.domain.library.repository.TrackRepository
import pw.vintr.music.core.domain.settings.repository.SettingsRepository
import pw.vintr.music.core.domain.user.repository.UserRepository

val coreDataModule = module {
    single<KeyValuePreferences> { SharedPreferencesKeyValue(get()) }
    single { UserPreferencesDataSource(get()) }
    single { ServerPreferencesDataSource(get()) }
    single { SettingsPreferencesDataSource(get()) }
    single<SettingsRepository> { SettingsRepositoryImpl(get()) }
    single { UserRemoteDataSource(get()) }
    single<UserRepository> { UserRepositoryImpl(get(), get()) }

    single { TrackRemoteDataSource(get()) }
    single<TrackRepository> { TrackRepositoryImpl(get(), get()) }
    single { ArtistRemoteDataSource(get()) }
    single<ArtistRepository> { ArtistRepositoryImpl(get(), get()) }
    single { AlbumRemoteDataSource(get()) }
    single<AlbumRepository> { AlbumRepositoryImpl(get(), get()) }
    single { SearchRemoteDataSource(get()) }
    single<SearchRepository> { SearchRepositoryImpl(get(), get()) }
}
