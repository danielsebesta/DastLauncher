plugins {
    id("dev.detekt")
}

detekt {
    buildUponDefaultConfig = true
    config.setFrom(rootProject.layout.projectDirectory.file("config/detekt/detekt.yml"))
    source.setFrom("src")
    if (project.path == ":core:designsystem") {
        baseline.set(rootProject.layout.projectDirectory.file("config/detekt/designsystem-baseline.xml"))
    }
}

if (project.path == ":core:designsystem") {
    tasks.matching { it.name == "check" }.configureEach {
        dependsOn("detektMain")
    }
}

dependencies {
    "detektPlugins"(libs.library("compose-rules-detekt"))
}
