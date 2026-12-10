plugins {
    id("vintr.feature")
}

kotlin {
    android {
        namespace = "pw.vintr.music.search"
    }

    sourceSets {
        commonMain.dependencies {
            api(project(":feature:search:api"))
            implementation(project(":feature:album-details:api"))
            implementation(project(":feature:artist-details:api"))
            implementation(project(":feature:track-action-sheet:api"))
            implementation(project(":core:audio"))
            implementation(project(":core:database"))
            implementation(project(":core:tools"))
            implementation(libs.koin.core)
            implementation(libs.koin.core.viewmodel)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)
            implementation(libs.jetbrains.navigation.compose)
        }
    }
}
