plugins {
    id("vintr.feature")
}

kotlin {
    android {
        namespace = "pw.vintr.music.root"
    }

    sourceSets {
        commonMain.dependencies {
            api(project(":feature:root:api"))
            implementation(project(":feature:home:impl"))
            implementation(project(":feature:search:impl"))
            implementation(project(":feature:library:impl"))
            implementation(project(":feature:menu:impl"))
            implementation(project(":feature:settings:impl"))
            implementation(project(":feature:equalizer:impl"))
            implementation(project(":feature:album-details:impl"))
            implementation(project(":feature:artist-details:impl"))
            implementation(project(":feature:artist-list:impl"))
            implementation(project(":feature:playlist:impl"))
            implementation(project(":feature:favorite:album-favorite-list:impl"))
            implementation(project(":feature:favorite:artist-favorite-list:impl"))
            implementation(project(":feature:now-playing:impl"))
            implementation(project(":feature:action-sheet:track:api"))
            implementation(project(":common:player"))
            implementation(project(":core:audio"))
            implementation(libs.koin.core)
            implementation(libs.koin.core.viewmodel)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)
            implementation(libs.jetbrains.navigation.compose)
        }
    }
}
