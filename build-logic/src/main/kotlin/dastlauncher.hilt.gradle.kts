plugins {
    id("com.google.devtools.ksp")
    id("com.google.dagger.hilt.android")
}

dependencies {
    "implementation"(libs.library("hilt-android"))
    "ksp"(libs.library("hilt-compiler"))
    // Hilt 2.61 reads Kotlin metadata only up to 2.4; Kotlin 2.5 needs a newer reader (google/dagger#5415).
    "ksp"(libs.library("kotlin-metadata-jvm"))
}
