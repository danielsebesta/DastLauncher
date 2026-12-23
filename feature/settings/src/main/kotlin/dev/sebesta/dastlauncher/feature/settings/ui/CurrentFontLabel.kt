package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import dev.sebesta.dastlauncher.core.designsystem.theme.LauncherFont
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings
import dev.sebesta.dastlauncher.feature.settings.R

@Composable
internal fun currentFontLabel(appearance: AppearanceSettings): String {
    val custom = appearance.customFont
    return when {
        custom != null -> custom.displayName ?: stringResource(R.string.settings_font_custom_fallback)

        else -> when (appearance.font) {
            LauncherFont.PlusJakartaSans -> stringResource(R.string.settings_font_plus_jakarta_sans)
            LauncherFont.System -> stringResource(R.string.settings_system_font_title)
            LauncherFont.Allo -> stringResource(R.string.settings_font_bundled)
        }
    }
}
