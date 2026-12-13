plugins {
    id("dastlauncher.android.library")
}

android {
    namespace = "dev.sebesta.dastlauncher.core.testing"
}

dependencies {
    api(libs.junit)
    api(libs.kotlinx.coroutines.test)
    api(platform(libs.androidx.compose.bom))
    api(libs.androidx.compose.ui.unit)
    api(libs.androidx.compose.ui.test.junit4)
    api(libs.roborazzi)
}
