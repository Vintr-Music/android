plugins {
    id("vintr.kmp.library")
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    android {
        namespace = "pw.vintr.music.core.domain"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:tools"))
            implementation(libs.koin.core)
            implementation(libs.kotlinx.serialization.json)
        }
    }
}
