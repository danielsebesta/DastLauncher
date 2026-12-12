plugins {
    id("dastlauncher.android.library")
    id("dastlauncher.hilt")
}

android {
    namespace = "dev.sebesta.dastlauncher.data.homerole"
}

dependencies {
    api(libs.kotlinx.coroutines.core)
    implementation(libs.androidx.activity)
}
