plugins {
    id("dastlauncher.android.library")
    id("dastlauncher.hilt")
    id("dastlauncher.room")
}

android {
    namespace = "dev.sebesta.dastlauncher.data.library"
}

dependencies {
    implementation(project(":core:datastore"))
    api(libs.kotlinx.coroutines.core)

    kspTest(libs.androidx.room.compiler)

    testImplementation(libs.androidx.test.core)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.robolectric)
}
