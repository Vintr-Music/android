plugins {
    id("vintr.compose.library")
}

kotlin {
    android {
        namespace = "pw.vintr.music.core.ui"
    }

    sourceSets {
        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
        }
    }
}
