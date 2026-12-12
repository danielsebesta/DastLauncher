package dev.sebesta.dastlauncher.core.designsystem.catalog

import com.github.takahirom.roborazzi.RoborazziOptions

/**
 * How every screenshot is compared with its golden: no changed-pixel budget. Goldens are recorded on Windows and
 * verified on Linux in CI, and that needed no tolerance. If a toolchain bump makes the two disagree, raise
 * `changeThreshold` here (0.01 accepts 1 % changed pixels) and say so in CONTRIBUTING.md.
 */
internal fun screenshotOptions(): RoborazziOptions = RoborazziOptions(
    compareOptions = RoborazziOptions.CompareOptions(changeThreshold = 0f),
)
