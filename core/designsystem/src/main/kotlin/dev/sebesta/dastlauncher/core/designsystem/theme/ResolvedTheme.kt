package dev.sebesta.dastlauncher.core.designsystem.theme

import androidx.compose.runtime.Immutable

@Immutable
data class ResolvedTheme(
    val darkTheme: Boolean,
    val pitchBlack: Boolean,
    val reducedEffects: Boolean,
)

fun resolveTheme(
    mode: ThemeMode,
    systemDark: Boolean,
    powerSave: Boolean,
    pitchBlack: Boolean = false,
): ResolvedTheme = ResolvedTheme(
    darkTheme = when (mode) {
        ThemeMode.System -> systemDark || powerSave
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    },
    pitchBlack = pitchBlack,
    reducedEffects = powerSave,
)
