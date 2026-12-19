package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.runtime.Composable
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting

internal interface SettingsCardGroupScope {
    fun setting(entry: SearchableSetting, content: @Composable () -> Unit)

    fun unindexed(content: @Composable () -> Unit)
}

internal fun <T> SettingsCardGroupScope.unindexed(items: List<T>, content: @Composable (T) -> Unit) {
    items.forEach { item -> unindexed { content(item) } }
}
