plugins {
    id("vintr.kmp.library")
}

kotlin {
    android {
        namespace = "pw.vintr.music.core.tools"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.ktor.client.core)
        }
    }
}
