plugins {
    id("vintr.kmp.library")
}

kotlin {
    android {
        namespace = "pw.vintr.music.core.network"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:data"))
            implementation(libs.koin.core)
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.logging)
            implementation(libs.ktor.client.content.negotiation)
        }
        androidMain.dependencies {
            implementation(libs.ktor.client.android)
            implementation(libs.ktor.serialization.gson)
        }
        jvmMain.dependencies {
            implementation(libs.ktor.client.java)
            implementation(libs.ktor.serialization.gson)
        }
        iosMain.dependencies {
            implementation(libs.ktor.client.darwin)
            implementation(libs.ktor.serialization.kotlinx.json)
        }
    }
}
