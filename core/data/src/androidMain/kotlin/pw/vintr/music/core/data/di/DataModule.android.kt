package pw.vintr.music.core.data.di

import org.koin.dsl.module
import pw.vintr.music.core.data.preferences.KeyValuePreferences
import pw.vintr.music.core.data.preferences.SharedPreferencesKeyValue

val coreDataPlatformModule = module {
    single<KeyValuePreferences> { SharedPreferencesKeyValue(get()) }
}
