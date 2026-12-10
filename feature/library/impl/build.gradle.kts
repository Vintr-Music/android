plugins {
    id("vintr.feature")
}

kotlin {
    android {
        namespace = "pw.vintr.music.library"
    }

    sourceSets {
        commonMain.dependencies {
            api(project(":feature:library:api"))
            implementation(project(":feature:artist-details:api"))
            implementation(project(":feature:artist-list:api"))
            implementation(project(":feature:favorite:album-favorite-list:api"))
            implementation(project(":feature:favorite:artist-favorite-list:api"))
            implementation(project(":feature:playlist:api"))
            implementation(libs.koin.core)
            implementation(libs.koin.core.viewmodel)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)
            implementation(libs.jetbrains.navigation.compose)
        }
    }
}
