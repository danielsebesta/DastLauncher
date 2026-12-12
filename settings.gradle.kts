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
include(":core:common")
include(":core:database")
include(":core:designsystem")
include(":core:model")
include(":core:testing")
include(":core:ui")
include(":data:apps")
include(":data:homerole")
include(":data:icons")
include(":data:search")
include(":data:usage")
include(":feature:home")
include(":feature:search")
