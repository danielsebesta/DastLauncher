package dev.sebesta.dastlauncher.core.designsystem.theme

import kotlin.time.Duration.Companion.milliseconds

/** How long something stays for the eye to find it. The timing of animations comes from the theme's motion scheme. */
object Durations {
    val RowHighlight = 1_600.milliseconds

    /** A coach mark shown as still text, with reduced motion: long enough to read a short line twice. */
    val StaticHint = 5_000.milliseconds
}
