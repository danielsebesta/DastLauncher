plugins {
    id("dastlauncher.android.test")
    id("dastlauncher.android.baselineprofile")
}

android {
    namespace = "dev.sebesta.dastlauncher.benchmark"

    targetProjectPath = ":app"

    buildTypes {
        create("benchmark")
    }

    defaultConfig {
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
}

tasks.named("check") {
    dependsOn(tasks.named("assemble"))
}

dependencies {
    implementation(libs.androidx.benchmark.macro.junit4)
    implementation(libs.androidx.test.ext.junit)
    implementation(libs.androidx.test.runner)
    implementation(libs.androidx.test.uiautomator)
}
