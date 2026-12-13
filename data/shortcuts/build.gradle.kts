plugins {
    id("dastlauncher.android.library")
    id("dastlauncher.hilt")
}

android {
    namespace = "dev.sebesta.dastlauncher.data.shortcuts"
}

dependencies {
    api(project(":core:model"))
    api(libs.kotlinx.coroutines.core)
    implementation(project(":core:common"))
    implementation(project(":data:widgets"))

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
