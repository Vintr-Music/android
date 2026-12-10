plugins {
    id("vintr.feature.api")
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    android {
        namespace = "pw.vintr.music.album.action.sheet.api"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.kotlinx.serialization.json)
        }
    }
}
