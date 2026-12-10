plugins {
    id("vintr.feature")
}

kotlin {
    android {
        namespace = "pw.vintr.music.menu"
    }

    sourceSets {
        commonMain.dependencies {
            api(project(":feature:menu:api"))
            implementation(project(":feature:confirm-dialog:api"))
            implementation(project(":feature:login:api"))
            implementation(project(":feature:settings:api"))
            implementation(project(":feature:server:api"))
            implementation(project(":feature:server:impl"))
            implementation(project(":core:audio"))
            implementation(libs.koin.core)
            implementation(libs.koin.core.viewmodel)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)
            implementation(libs.jetbrains.navigation.compose)
        }
    }
}
