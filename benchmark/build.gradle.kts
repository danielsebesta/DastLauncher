plugins {
    id("dastlauncher.android.test")
    id("dastlauncher.android.baselineprofile")
}

android {
    namespace = "dev.sebesta.dastlauncher.benchmark"

    // Measure the app as it runs in production, and generate the profile against the same build.
    targetProjectPath = ":app"

    // A test module pairs each of its build types with the app's build type of the same name, so this one gives the
    // `benchmarkBenchmark` variant, which measures the app's `benchmark` build.
    buildTypes {
        create("benchmark")
    }

    defaultConfig {
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
}

// CI has no device, so the instrumented tests never run there. Compiling the module in `check` still catches a
// benchmark that no longer builds.
tasks.named("check") {
    dependsOn(tasks.named("assemble"))
}

dependencies {
    implementation(libs.androidx.benchmark.macro.junit4)
    implementation(libs.androidx.test.ext.junit)
    implementation(libs.androidx.test.runner)
    implementation(libs.androidx.test.uiautomator)
}
