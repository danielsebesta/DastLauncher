package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.runtime.Composable
import dev.sebesta.dastlauncher.core.ui.input.LauncherKeyAction
import dev.sebesta.dastlauncher.core.ui.input.LauncherKeyHandler
import dev.sebesta.dastlauncher.core.ui.input.LauncherKeyHost
import dev.sebesta.dastlauncher.core.ui.input.currentLauncherKeyHost

/**
 * Answers the launcher keys no focused element took while home is the surface showing: Start, Menu and X open home's
 * menu, Y and Select search, L1, R1 and the page keys step the sections, Home and End go to the ends.
 */
@Composable
internal fun HomeKeyHandler(
    enabled: Boolean,
    shownEntry: () -> Int,
    lastEntry: Int,
    onIntent: (HomeKeyIntent) -> Unit,
    host: LauncherKeyHost? = currentLauncherKeyHost(),
) {
    val handler: (LauncherKeyAction) -> Boolean = { action ->
        val intent = homeKeyIntent(action, shownEntry(), lastEntry)
        intent?.let(onIntent)
        intent != null
    }
    LauncherKeyHandler(enabled, host, handler)
}
