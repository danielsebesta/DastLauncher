package dev.sebesta.dastlauncher.core.designsystem.theme

import androidx.compose.runtime.Immutable

/**
 * What a [ThemeMode] comes to under the current conditions.
 *
 * @property darkTheme whether the dark scheme is used.
 * @property pitchBlack whether the lowest dark surfaces are black; only ever true together with [darkTheme].
 * @property reducedEffects whether heavy effects pause: battery saver is on, whatever theme was chosen.
 */
@Immutable
data class ResolvedTheme(
    val darkTheme: Boolean,
    val pitchBlack: Boolean,
    val reducedEffects: Boolean,
)

/**
 * Picks the theme from the user's choice, the platform's night mode and battery saver. Only [ThemeMode.System] reacts
 * to battery saver by going dark; an explicit choice is kept (design brief, section 11).
 */
fun resolveTheme(mode: ThemeMode, systemDark: Boolean, powerSave: Boolean): ResolvedTheme = ResolvedTheme(
    darkTheme = when (mode) {
        ThemeMode.System -> systemDark || powerSave
        ThemeMode.Light -> false
        ThemeMode.Dark, ThemeMode.PureBlack -> true
    },
    pitchBlack = mode == ThemeMode.PureBlack,
    reducedEffects = powerSave,
)
