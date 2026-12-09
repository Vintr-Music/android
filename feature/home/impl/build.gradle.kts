plugins {
    id("vintr.feature")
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
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)
            implementation(libs.jetbrains.navigation.compose)
            implementation(libs.kotlinx.datetime)
        }
        androidMain.dependencies {
            implementation(libs.koin.android)
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.serialization.gson)
        }
    }
}
