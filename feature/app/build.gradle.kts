plugins {
    id("vintr.feature")
}

kotlin {
    android {
        namespace = "pw.vintr.music.feature.app"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:data"))
            implementation(project(":core:network"))
            implementation(project(":core:database"))
            implementation(project(":core:audio"))
            implementation(project(":core:tools"))
            implementation(project(":common:favorite"))
            implementation(project(":common:player"))
            implementation(project(":feature:home:impl"))
            implementation(project(":feature:search:impl"))
            implementation(project(":feature:library:impl"))
            implementation(project(":feature:artist-list:impl"))
            implementation(project(":feature:favorite:album-favorite-list:impl"))
            implementation(project(":feature:favorite:artist-favorite-list:impl"))
            implementation(project(":feature:playlist:impl"))
            implementation(project(":feature:server:impl"))
            implementation(project(":feature:now-playing:impl"))
            implementation(project(":feature:album-details:impl"))
            implementation(project(":feature:artist-details:impl"))
            implementation(project(":feature:action-sheet:track:impl"))
            implementation(project(":feature:action-sheet:album:impl"))
            implementation(project(":feature:menu:impl"))
            implementation(project(":feature:menu:api"))
            implementation(project(":feature:settings:impl"))
            implementation(project(":feature:equalizer:impl"))
            implementation(project(":feature:confirm-dialog:impl"))
            implementation(project(":feature:root:impl"))
            implementation(project(":feature:login:impl"))
            implementation(project(":feature:register:impl"))
            implementation(libs.koin.core)
            implementation(libs.koin.core.viewmodel)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)
            implementation(libs.jetbrains.navigation.compose)
        }
        androidMain.dependencies {
            implementation(libs.koin.android)
            implementation(libs.androidx.preference.ktx)
            implementation(libs.coil.network.okhttp)
            implementation(libs.media3.datasource.okhttp)
            implementation(libs.accompanist.permissions)
        }
        jvmMain.dependencies {
            implementation(libs.coil.network.okhttp)
            implementation(libs.ktor.client.okhttp)
            // Registers Dispatchers.Main for BaseInteractor / BaseViewModel on desktop.
            implementation(libs.kotlinx.coroutines.swing)
        }
        iosMain.dependencies {
            implementation(libs.coil.network.ktor3)
            implementation(libs.ktor.client.darwin)
        }
    }
}
