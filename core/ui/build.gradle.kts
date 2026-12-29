plugins {
    id("vintr.compose.library")
}

kotlin {
    android {
        namespace = "pw.vintr.music.core.ui"
    }

    sourceSets {
        commonMain.dependencies {
            api(libs.haze)
            api(libs.haze.blur)
        }
        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
        }
    }
}
