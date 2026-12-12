plugins {
    id("dev.detekt")
}

detekt {
    buildUponDefaultConfig = true
    config.setFrom(rootProject.layout.projectDirectory.file("config/detekt/detekt.yml"))
    // The default covers src/main and src/test only, so code in src/debug or src/androidTest would go unchecked.
    source.setFrom("src")
}

dependencies {
    "detektPlugins"(libs.library("compose-rules-detekt"))
}
