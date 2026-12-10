plugins {
    id("vintr.feature")
}

kotlin {
    android {
        namespace = "pw.vintr.music.login"
    }

    sourceSets {
        commonMain.dependencies {
            api(project(":feature:login:api"))
            implementation(project(":feature:register:api"))
            implementation(project(":feature:server:api"))
            implementation(libs.koin.core)
            implementation(libs.koin.core.viewmodel)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)
            implementation(libs.jetbrains.navigation.compose)
        }
    }
}
