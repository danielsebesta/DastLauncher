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
    // ModesStore exposes LauncherMode/RestoredModes, so callers need the model on their compile classpath.
    api(project(":core:model"))
    api(libs.kotlinx.coroutines.core)

    kspTest(libs.androidx.room.compiler)

    testImplementation(libs.androidx.test.core)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.robolectric)
}
