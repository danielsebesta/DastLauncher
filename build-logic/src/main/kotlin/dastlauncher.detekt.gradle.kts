plugins {
    id("dev.detekt")
}

detekt {
    buildUponDefaultConfig = true
    config.setFrom(rootProject.layout.projectDirectory.file("config/detekt/detekt.yml"))
    // The default covers src/main and src/test only, so code in src/debug or src/androidTest would go unchecked.
    source.setFrom("src")
    // Typed tasks (detektMain, and on Android detektDebug / detektRelease) are created by the
    // detekt plugin with the compilation classpath. Do not set libraries or classpath here.
    if (project.path == ":core:designsystem") {
        baseline.set(rootProject.layout.projectDirectory.file("config/detekt/designsystem-baseline.xml"))
    }
}

// The plain detekt task stays on check for every module. Only the designsystem pilot also runs
// the typed entry point. On Android, detektMain depends on the per-variant typed tasks.
if (project.path == ":core:designsystem") {
    tasks.matching { it.name == "check" }.configureEach {
        dependsOn("detektMain")
    }
}

dependencies {
    "detektPlugins"(libs.library("compose-rules-detekt"))
}
