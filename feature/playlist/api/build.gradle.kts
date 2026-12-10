plugins {
    id("vintr.feature.api")
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    android {
        namespace = "pw.vintr.music.playlist.api"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:network"))
            implementation(project(":core:tools"))
            implementation(libs.kotlinx.serialization.json)
        }
    }
}
