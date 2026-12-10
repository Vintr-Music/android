package pw.vintr.music.app.di

import org.koin.core.module.Module
import org.koin.dsl.module
import pw.vintr.music.core.data.preferences.InMemoryKeyValuePreferences
import pw.vintr.music.core.data.preferences.KeyValuePreferences

actual val platformModules: List<Module> = listOf(
    module {
        single<KeyValuePreferences> { InMemoryKeyValuePreferences() }
    },
)
