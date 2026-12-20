package dev.sebesta.dastlauncher.core.testing

import com.dropbox.differ.SimpleImageComparator
import com.github.takahirom.roborazzi.RoborazziOptions

fun screenshotOptions(): RoborazziOptions = RoborazziOptions(
    compareOptions = RoborazziOptions.CompareOptions(
        changeThreshold = 0f,
        imageComparator = SimpleImageComparator(maxDistance = RASTERIZATION_NOISE_DISTANCE),
    ),
)

private const val RASTERIZATION_NOISE_DISTANCE = 0.06f
