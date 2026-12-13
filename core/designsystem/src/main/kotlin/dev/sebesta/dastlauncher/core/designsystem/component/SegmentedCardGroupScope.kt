package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.foundation.layout.LayoutScopeMarker
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * DSL scope for listing rows inside [SegmentedCardGroup].
 *
 * Callers declare rows fluently with [item] or [items] (including conditional `if (...) item { ... }` blocks);
 * [SegmentedCardGroup] resolves the final row count automatically and wraps each row in [SegmentedCardRow].
 */
@LayoutScopeMarker
interface SegmentedCardGroupScope {
    /** Adds one row to the segmented card group. */
    fun item(modifier: Modifier = Modifier, content: @Composable () -> Unit)
}

/** Adds one row per element in [items] to the segmented card group. */
inline fun <T> SegmentedCardGroupScope.items(
    items: List<T>,
    crossinline itemContent: @Composable (T) -> Unit,
) {
    items.forEach { entry ->
        item { itemContent(entry) }
    }
}
