plugins {
    id("vintr.compose.library")
}

kotlin {
    android {
        namespace = "pw.vintr.music.player"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:ui"))
            implementation(project(":core:audio"))
            implementation(project(":core:domain"))
        }
    }
}
