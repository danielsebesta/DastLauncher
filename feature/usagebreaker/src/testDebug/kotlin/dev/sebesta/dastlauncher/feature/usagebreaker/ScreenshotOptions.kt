package dev.sebesta.dastlauncher.feature.usagebreaker

import com.github.takahirom.roborazzi.RoborazziOptions

/** No changed-pixel budget, as for the design system: goldens recorded on Windows verify on Linux (CONTRIBUTING.md). */
internal fun screenshotOptions(): RoborazziOptions = RoborazziOptions(
    compareOptions = RoborazziOptions.CompareOptions(changeThreshold = 0f),
)
