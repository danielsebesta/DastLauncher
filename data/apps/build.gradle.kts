plugins {
    id("dastlauncher.android.library")
    id("dastlauncher.hilt")
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "dev.sebesta.dastlauncher.data.apps"
}

dependencies {
    api(project(":core:model"))
    api(project(":data:library"))
    api(libs.kotlinx.coroutines.core)
    implementation(project(":core:common"))
    implementation(project(":data:homerole"))
    implementation(project(":data:icons"))
    implementation(project(":data:library"))
    implementation(libs.kotlinx.serialization.json)

    testImplementation(project(":core:testing"))
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.robolectric)
    testImplementation(libs.turbine)
}
