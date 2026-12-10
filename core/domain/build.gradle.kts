plugins {
    id("vintr.kmp.library")
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.kotlin.compose)
}

compose.resources {
    packageOfResClass = "pw.vintr.music.core.domain.resources"
    publicResClass = true
}

kotlin {
    android {
        namespace = "pw.vintr.music.core.domain"
        androidResources {
            enable = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:tools"))
            implementation(libs.koin.core)
            implementation(libs.kotlinx.serialization.json)
            implementation(compose.runtime)
            api(compose.components.resources)
        }
    }
}
