package dev.sebesta.dastlauncher.theme

import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.sebesta.dastlauncher.core.designsystem.systembars.LocalSystemBarIconsHost
import dev.sebesta.dastlauncher.core.designsystem.systembars.SystemBarIcons
import dev.sebesta.dastlauncher.core.designsystem.systembars.SystemBarIconsHost
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.core.designsystem.theme.rememberPowerSaveMode
import dev.sebesta.dastlauncher.core.designsystem.theme.resolveTheme

/**
 * The theme every DastLauncher screen draws in, following the stored appearance settings and font choice: a theme,
 * black background, font or dynamic-colour change applies while a screen is open (settings spec rule 26). System bar
 * icon colours follow the resolved theme, not the system night mode alone, unless a screen asks the window's
 * [SystemBarIconsHost] for the tone of what is behind its bars, as home and search do.
 */
@Composable
fun AppTheme(viewModel: AppThemeViewModel = hiltViewModel(), content: @Composable () -> Unit) {
    val appearance by viewModel.appearance.collectAsStateWithLifecycle()
    val barIcons = remember { SystemBarIconsHost() }
    AppearanceTheme(appearance = appearance) {
        ApplyLauncherSystemBars(themeMode = appearance.theme, host = barIcons)
        CompositionLocalProvider(LocalSystemBarIconsHost provides barIcons, content = content)
    }
}

@Composable
private fun ApplyLauncherSystemBars(themeMode: ThemeMode, host: SystemBarIconsHost) {
    val activity = LocalActivity.current as? ComponentActivity ?: return
    val powerSave by rememberPowerSaveMode()
    val darkTheme = resolveTheme(
        mode = themeMode,
        systemDark = isSystemInDarkTheme(),
        powerSave = powerSave,
    ).darkTheme
    // The only writer of the bars' icon tone: a screen's request is read here, so no effect order can override it.
    val icons = host.current ?: SystemBarIcons.forTheme(darkTheme)
    SideEffect {
        activity.enableLauncherEdgeToEdge(darkTheme, icons)
    }
}
