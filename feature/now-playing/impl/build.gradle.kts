plugins {
    id("vintr.feature")
}

kotlin {
    android {
        namespace = "pw.vintr.music.nowplaying"
    }

    sourceSets {
        commonMain.dependencies {
            api(project(":feature:now-playing:api"))
            implementation(project(":common:player"))
            implementation(project(":feature:action-sheet:track:api"))
            implementation(project(":core:audio"))
            implementation(project(":core:tools"))
            implementation(libs.koin.core)
            implementation(libs.koin.core.viewmodel)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)
            implementation(libs.jetbrains.navigation.compose)
            implementation(libs.reorderable)
        }
    }
}
