package dev.sebesta.dastlauncher.theme

import androidx.compose.runtime.Composable
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings

@Composable
internal fun AppearanceTheme(
    appearance: AppearanceSettings,
    monochrome: Boolean = false,
    content: @Composable () -> Unit,
) {
    DastLauncherTheme(
        themeMode = appearance.theme,
        pitchBlack = appearance.pitchBlack,
        font = appearance.font,
        fontSize = appearance.fontSize,
        listDensity = appearance.listDensity,
        monochrome = monochrome,
        content = content,
    )
}
