plugins {
    id("vintr.kmp.library")
    alias(libs.plugins.ksp)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    android {
        namespace = "pw.vintr.music.core.database"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.koin.core)
            api(libs.room.runtime)
            api(libs.sqlite.bundled)
            implementation(libs.kotlinx.serialization.json)
        }
        androidMain.dependencies {
            implementation(libs.koin.android)
        }
    }
}

dependencies {
    add("kspAndroid", libs.room.compiler)
    add("kspJvm", libs.room.compiler)
    add("kspIosArm64", libs.room.compiler)
    add("kspIosSimulatorArm64", libs.room.compiler)
}
