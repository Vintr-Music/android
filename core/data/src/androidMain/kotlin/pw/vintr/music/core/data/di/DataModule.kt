package pw.vintr.music.core.data.di

import org.koin.dsl.module
import pw.vintr.music.core.data.user.repository.UserRepositoryImpl
import pw.vintr.music.core.data.user.source.UserPreferencesDataSource
import pw.vintr.music.core.data.user.source.UserRemoteDataSource
import pw.vintr.music.core.domain.user.repository.UserRepository

val coreDataModule = module {
    single { UserPreferencesDataSource(get()) }
    single { UserRemoteDataSource(get()) }
    single<UserRepository> { UserRepositoryImpl(get(), get()) }
}
