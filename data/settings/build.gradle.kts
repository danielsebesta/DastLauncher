plugins {
    id("dastlauncher.android.library")
    id("dastlauncher.hilt")
}

android {
    namespace = "dev.sebesta.dastlauncher.data.settings"
}

dependencies {
    api(project(":core:datastore"))
    api(project(":core:model"))
    api(project(":core:gestures"))
    api(libs.kotlinx.coroutines.core)
    implementation(libs.androidx.datastore.preferences)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
