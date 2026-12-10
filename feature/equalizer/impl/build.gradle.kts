plugins {
    id("vintr.feature")
}

kotlin {
    android {
        namespace = "pw.vintr.music.equalizer"
    }

    sourceSets {
        commonMain.dependencies {
            api(project(":feature:equalizer:api"))
            implementation(project(":core:audio"))
            implementation(project(":core:tools"))
            implementation(libs.koin.core)
            implementation(libs.koin.core.viewmodel)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)
            implementation(libs.jetbrains.navigation.compose)
        }
    }
}
