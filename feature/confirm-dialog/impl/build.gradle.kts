plugins {
    id("vintr.feature")
}

kotlin {
    android {
        namespace = "pw.vintr.music.confirmdialog"
    }

    sourceSets {
        commonMain.dependencies {
            api(project(":feature:confirm-dialog:api"))
            implementation(libs.koin.core)
            implementation(libs.koin.core.viewmodel)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)
            implementation(libs.jetbrains.navigation.compose)
        }
    }
}
