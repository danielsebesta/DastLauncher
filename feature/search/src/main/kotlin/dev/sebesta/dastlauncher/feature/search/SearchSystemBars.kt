package dev.sebesta.dastlauncher.feature.search

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import dev.sebesta.dastlauncher.core.designsystem.systembars.RequestSystemBarBackdrop
import dev.sebesta.dastlauncher.core.designsystem.systembars.SystemBarBackdrop
import dev.sebesta.dastlauncher.core.designsystem.systembars.SystemBarLayer

@Composable
internal fun ApplySearchSystemBars() {
    RequestSystemBarBackdrop(SystemBarBackdrop.overSurface(MaterialTheme.colorScheme.surface), SystemBarLayer.Overlay)
}
