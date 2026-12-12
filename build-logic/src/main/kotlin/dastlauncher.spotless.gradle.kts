// Formats Kotlin sources and Gradle scripts with ktlint. The root project also covers build-logic, which is a
// separate build and cannot apply its own convention plugins.
plugins {
    id("com.diffplug.spotless")
}

val ktlintVersion = libs.findVersion("ktlint").get().requiredVersion
val composeRules = libs.library("compose-rules-ktlint").get()
val composeRulesCoordinates = "${composeRules.module}:${composeRules.versionConstraint.requiredVersion}"
val isRoot = project == rootProject
val editorConfig = rootProject.file(".editorconfig")

// Spotless ignores rule switches in .editorconfig, so they live here. Like the IntelliJ formatter, keep a signature
// on one line or one parameter per line, as the author chose.
val ktlintRuleSwitches = mapOf(
    "ktlint_standard_class-signature" to "disabled",
    "ktlint_standard_function-signature" to "disabled",
)

spotless {
    kotlin {
        if (isRoot) target("build-logic/src/**/*.kt") else target("src/**/*.kt")
        ktlint(ktlintVersion)
            .setEditorConfigPath(editorConfig)
            .editorConfigOverride(ktlintRuleSwitches)
            .customRuleSets(listOf(composeRulesCoordinates))
    }
    kotlinGradle {
        if (isRoot) {
            target("*.gradle.kts", "build-logic/*.gradle.kts", "build-logic/src/**/*.gradle.kts")
        } else {
            target("*.gradle.kts")
        }
        ktlint(ktlintVersion)
            .setEditorConfigPath(editorConfig)
            .editorConfigOverride(ktlintRuleSwitches)
    }
}
