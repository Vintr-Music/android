plugins {
    id("vintr.feature")
}

kotlin {
    android {
        namespace = "pw.vintr.music.settings"
    }

    sourceSets {
        commonMain.dependencies {
            api(project(":feature:settings:api"))
            implementation(project(":feature:equalizer:api"))
            implementation(libs.koin.core)
            implementation(libs.koin.core.viewmodel)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)
            implementation(libs.jetbrains.navigation.compose)
        }
    }
}
