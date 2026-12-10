plugins {
    id("vintr.feature")
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    android {
        namespace = "pw.vintr.music.playlist"
    }

    sourceSets {
        commonMain.dependencies {
            api(project(":feature:playlist:api"))
            implementation(project(":feature:action-sheet:track:api"))
            implementation(project(":core:data"))
            implementation(project(":core:domain"))
            implementation(project(":core:network"))
            implementation(project(":core:audio"))
            implementation(project(":core:tools"))
            implementation(libs.koin.core)
            implementation(libs.koin.core.viewmodel)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)
            implementation(libs.jetbrains.navigation.compose)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.ktor.client.core)
            implementation(libs.reorderable)
        }
    }
}
