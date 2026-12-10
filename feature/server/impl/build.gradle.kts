plugins {
    id("vintr.feature")
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    android {
        namespace = "pw.vintr.music.server"
    }

    sourceSets {
        commonMain.dependencies {
            api(project(":feature:server:api"))
            implementation(project(":feature:root:api"))
            implementation(project(":core:data"))
            implementation(project(":core:network"))
            implementation(project(":core:tools"))
            implementation(project(":core:audio"))
            implementation(libs.koin.core)
            implementation(libs.koin.core.viewmodel)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)
            implementation(libs.jetbrains.navigation.compose)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.ktor.client.core)
            implementation(libs.kotlinx.datetime)
        }
        androidMain.dependencies {
            implementation(libs.camera.core)
            implementation(libs.camera.camera2)
            implementation(libs.camera.view)
            implementation(libs.camera.lifecycle)
            implementation(libs.zxing.core)
            implementation(libs.accompanist.permissions)
        }
        jvmMain.dependencies {
            implementation(libs.zxing.core)
        }
    }
}