plugins {
    id("dastlauncher.android.library")
    id("dastlauncher.room")
}

android {
    namespace = "dev.sebesta.dastlauncher.core.database"
}

dependencies {
    kspTest(libs.androidx.room.compiler)

    testImplementation(libs.androidx.test.core)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.robolectric)
}
