import com.android.build.api.dsl.CommonExtension

plugins {
    id("io.github.takahirom.roborazzi")
}

extensions.configure<CommonExtension> {
    testOptions.unitTests.isIncludeAndroidResources = true
}

roborazzi {
    outputDir.set(layout.projectDirectory.dir("src/test/screenshots"))
}

dependencies {
    "debugImplementation"(libs.library("androidx-compose-ui-test-manifest"))
    "testImplementation"(platform(libs.library("androidx-compose-bom")))
    "testImplementation"(libs.library("androidx-compose-ui-test-junit4"))
    "testImplementation"(libs.library("androidx-test-core"))
    "testImplementation"(libs.library("junit"))
    "testImplementation"(libs.library("robolectric"))
    "testImplementation"(libs.library("roborazzi"))
    "testImplementation"(libs.library("roborazzi-compose"))
}
