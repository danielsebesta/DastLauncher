pluginManagement {
    includeBuild("build-logic")
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    // Downloads the JDK toolchain when it is not installed. Settings plugins cannot read the version catalog.
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "DastLauncher"

include(":app")
include(":benchmark")

// Every module under core/, data/ and feature/ with a build script is included, so adding a module
// does not touch this file and parallel pull requests do not conflict here.
listOf("core", "data", "feature").forEach { group ->
    rootDir.resolve(group).listFiles()
        ?.filter { it.resolve("build.gradle.kts").isFile }
        ?.sortedBy { it.name }
        ?.forEach { include(":$group:${it.name}") }
}
