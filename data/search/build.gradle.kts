plugins {
    id("dastlauncher.android.library")
    id("dastlauncher.hilt")
}

android {
    namespace = "dev.sebesta.dastlauncher.data.search"

    testOptions {
        unitTests {
            // The settings rows are built from string resources, so the tests read the merged resources.
            isIncludeAndroidResources = true
        }
    }
}

dependencies {
    api(project(":core:model"))
    api(project(":data:usage"))
    implementation(project(":core:common"))
    implementation(project(":core:datastore"))
    implementation(project(":data:apps"))
    // The active mode's hidden apps must not appear in search: ModesStore
    // (data:library) and the manual pin (data:settings) resolve it in
    // SearchModule. Explicit, not left to data:apps' api re-export.
    implementation(project(":data:library"))
    implementation(project(":data:settings"))
    api(libs.kotlinx.coroutines.core)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.datastore.preferences)

    testImplementation(libs.androidx.test.core)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.robolectric)
    testImplementation(libs.turbine)
}
