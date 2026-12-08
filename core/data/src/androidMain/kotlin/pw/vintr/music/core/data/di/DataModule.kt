package pw.vintr.music.core.data.di

import org.koin.dsl.module
import pw.vintr.music.core.data.preferences.KeyValuePreferences
import pw.vintr.music.core.data.preferences.SharedPreferencesKeyValue
import pw.vintr.music.core.data.server.source.ServerPreferencesDataSource
import pw.vintr.music.core.data.user.repository.UserRepositoryImpl
import pw.vintr.music.core.data.user.source.UserPreferencesDataSource
import pw.vintr.music.core.data.user.source.UserRemoteDataSource
import pw.vintr.music.core.domain.user.repository.UserRepository

val coreDataModule = module {
    single<KeyValuePreferences> { SharedPreferencesKeyValue(get()) }
    single { UserPreferencesDataSource(get()) }
    single { ServerPreferencesDataSource(get()) }
    single { UserRemoteDataSource(get()) }
    single<UserRepository> { UserRepositoryImpl(get(), get()) }
}
