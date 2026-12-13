plugins {
    id("dastlauncher.android.library")
    id("dastlauncher.android.compose")
    id("dastlauncher.hilt")
}

android {
    namespace = "dev.sebesta.dastlauncher.data.homerole"
}

dependencies {
    api(libs.kotlinx.coroutines.core)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.activity.compose)
}
