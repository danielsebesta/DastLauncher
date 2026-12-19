package dev.sebesta.dastlauncher.core.testing

import com.github.takahirom.roborazzi.RoborazziOptions

fun screenshotOptions(): RoborazziOptions = RoborazziOptions(
    compareOptions = RoborazziOptions.CompareOptions(changeThreshold = 0f),
)
