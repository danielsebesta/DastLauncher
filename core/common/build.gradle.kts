plugins {
    id("dastlauncher.android.library")
    id("dastlauncher.hilt")
}

android {
    namespace = "dev.sebesta.dastlauncher.core.common"
}

dependencies {
    api(libs.kotlinx.coroutines.core)
    implementation(libs.androidx.core.ktx)

    testImplementation(libs.junit)
}
