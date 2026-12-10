plugins {
    id("vintr.feature")
}

kotlin {
    android {
        namespace = "pw.vintr.music.favorite.artistfavoritelist"
    }

    sourceSets {
        commonMain.dependencies {
            api(project(":feature:favorite:artist-favorite-list:api"))
            implementation(project(":common:favorite"))
            implementation(project(":feature:artist-details:api"))
            implementation(libs.koin.core)
            implementation(libs.koin.core.viewmodel)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)
            implementation(libs.jetbrains.navigation.compose)
        }
    }
}
