package dev.sebesta.dastlauncher.core.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.staticCompositionLocalOf
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

val LocalWidgetColumnPadding = staticCompositionLocalOf { PaddingValues(horizontal = Spacing.Large) }
