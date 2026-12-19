package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.foundation.layout.LayoutScopeMarker
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@LayoutScopeMarker
interface SegmentedCardGroupScope {
    fun item(modifier: Modifier = Modifier, content: @Composable () -> Unit)
}

inline fun <T> SegmentedCardGroupScope.items(
    items: List<T>,
    crossinline itemContent: @Composable (T) -> Unit,
) {
    items.forEach { entry ->
        item { itemContent(entry) }
    }
}
