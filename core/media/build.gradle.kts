plugins {
    id("dastlauncher.jvm.library")
}

dependencies {
    implementation(project(":core:model"))

    testImplementation(libs.junit)
}
