plugins {
    id("vintr.kmp.library")
}

kotlin {
    android {
        namespace = "pw.vintr.music.core.data"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:domain"))
            implementation(project(":core:database"))
            implementation(project(":core:tools"))
            implementation(libs.koin.core)
        }
        androidMain.dependencies {
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.serialization.gson)
        }
    }
}
