package dev.sebesta.dastlauncher.theme

import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.core.designsystem.theme.rememberPowerSaveMode
import dev.sebesta.dastlauncher.core.designsystem.theme.resolveTheme

/**
 * The theme every DastLauncher screen draws in, following the stored appearance settings and font choice: a theme,
 * black background, font or dynamic-colour change applies while a screen is open (settings spec rule 26). System bar
 * icon colours follow the resolved theme, not the system night mode alone.
 */
@Composable
fun AppTheme(viewModel: AppThemeViewModel = hiltViewModel(), content: @Composable () -> Unit) {
    val appearance by viewModel.appearance.collectAsStateWithLifecycle()
    AppearanceTheme(appearance = appearance) {
        ApplyLauncherSystemBars(themeMode = appearance.theme)
        content()
    }
}

@Composable
private fun ApplyLauncherSystemBars(themeMode: ThemeMode) {
    val activity = LocalActivity.current as? ComponentActivity ?: return
    val powerSave by rememberPowerSaveMode()
    val darkTheme = resolveTheme(
        mode = themeMode,
        systemDark = isSystemInDarkTheme(),
        powerSave = powerSave,
    ).darkTheme
    SideEffect {
        activity.enableLauncherEdgeToEdge(darkTheme)
    }
}
