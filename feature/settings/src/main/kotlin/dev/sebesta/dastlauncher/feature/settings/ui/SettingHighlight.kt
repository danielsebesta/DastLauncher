package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.runtime.compositionLocalOf
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting

internal data class SettingHighlight(val target: SearchableSetting?, val onShown: () -> Unit)

internal val LocalSettingHighlight = compositionLocalOf { SettingHighlight(target = null, onShown = {}) }
