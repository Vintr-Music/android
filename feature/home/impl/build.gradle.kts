plugins {
    id("vintr.feature")
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    android {
        namespace = "pw.vintr.music.home"
    }

    sourceSets {
        commonMain.dependencies {
            api(project(":feature:home:api"))
            implementation(project(":feature:album-details:api"))
            implementation(project(":core:audio"))
            implementation(project(":core:data"))
            implementation(project(":core:network"))
            implementation(project(":core:tools"))
            implementation(libs.koin.core)
            implementation(libs.koin.core.viewmodel)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)
            implementation(libs.jetbrains.navigation.compose)
            implementation(libs.kotlinx.datetime)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.ktor.client.core)
        }
    }
}
