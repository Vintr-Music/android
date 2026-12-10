plugins {
    id("vintr.feature")
}

kotlin {
    android {
        namespace = "pw.vintr.music.albumdetails"
    }

    sourceSets {
        commonMain.dependencies {
            api(project(":feature:album-details:api"))
            implementation(project(":feature:action-sheet:album:api"))
            implementation(project(":feature:action-sheet:track:api"))
            implementation(project(":common:favorite"))
            implementation(project(":core:audio"))
            implementation(libs.koin.core)
            implementation(libs.koin.core.viewmodel)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)
            implementation(libs.jetbrains.navigation.compose)
        }
    }
}
