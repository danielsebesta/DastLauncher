plugins {
    id("dastlauncher.android.library")
    id("dastlauncher.hilt")
}

android {
    namespace = "dev.sebesta.dastlauncher.data.usage"
}

dependencies {
    api(libs.kotlinx.coroutines.core)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
