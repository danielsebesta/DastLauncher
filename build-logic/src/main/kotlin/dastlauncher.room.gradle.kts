plugins {
    id("com.google.devtools.ksp")
    id("androidx.room3")
}

room3 {
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    "implementation"(libs.library("androidx-room-runtime"))
    "ksp"(libs.library("androidx-room-compiler"))
}
