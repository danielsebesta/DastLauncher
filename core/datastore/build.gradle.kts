plugins {
    id("dastlauncher.android.library")
    id("dastlauncher.hilt")
}

android {
    namespace = "dev.sebesta.dastlauncher.core.datastore"
}

dependencies {
    api(project(":core:designsystem"))
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.room.runtime)
    implementation(libs.kotlinx.coroutines.core)

    testImplementation(libs.androidx.test.core)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.robolectric)
}

// StoreRegistrationTest scans every Kotlin file under src/main in the whole repository at runtime
// (StoreSourceScanner.mainSources), including files in other modules. Declare those files as inputs of the
// unit-test tasks, so adding a store anywhere invalidates the cached test result instead of letting
// Gradle restore a green FROM-CACHE pass that never saw the new file.
tasks.withType<Test>().configureEach {
    inputs.files(
        rootProject.fileTree(".") {
            include("**/src/main/**/*.kt")
            exclude("**/build/**")
        },
    )
}
