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
            implementation(libs.ktor.serialization.kotlinx.json)
        }
        androidMain.dependencies {
            implementation(libs.ktor.client.android)
        }
        jvmMain.dependencies {
            // OkHttp: avoids JDK HttpClient Expect:100-continue EOF and CIO intermittent 404s
            // against Express with connection: close under concurrent requests.
            implementation(libs.ktor.client.okhttp)
        }
        iosMain.dependencies {
            implementation(libs.ktor.client.darwin)
        }
    }
}
