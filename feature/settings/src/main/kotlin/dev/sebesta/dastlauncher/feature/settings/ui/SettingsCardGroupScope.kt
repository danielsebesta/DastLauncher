package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.runtime.Composable
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting

/** The rows of a settings card group. There is deliberately no plain `item`: a setting row names its index entry. */
internal interface SettingsCardGroupScope {
    /** A row that changes or shows a setting; [entry] is its line in the search index. */
    fun setting(entry: SearchableSetting, content: @Composable () -> Unit)

    /** A row that is no setting of its own: a link to a section, an app the user installed, a search result. */
    fun unindexed(content: @Composable () -> Unit)
}

/** [SettingsCardGroupScope.unindexed] for each of [items]. */
internal fun <T> SettingsCardGroupScope.unindexed(items: List<T>, content: @Composable (T) -> Unit) {
    items.forEach { item -> unindexed { content(item) } }
}
