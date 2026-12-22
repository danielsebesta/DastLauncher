package dev.sebesta.dastlauncher.feature.widgets.ui

import android.appwidget.AppWidgetHostView
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.ui.LocalWidgetColumnPadding
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacement

@Composable
internal fun widgetSidePadding(
    placement: WidgetPlacement,
    view: AppWidgetHostView?,
    margins: PaddingValues = LocalWidgetColumnPadding.current,
): PaddingValues {
    if (placement.fullWidth) return PaddingValues()
    val own = with(LocalDensity.current) {
        (view?.paddingLeft ?: 0).toDp() to (view?.paddingRight ?: 0).toDp()
    }
    return PaddingValues.Absolute(
        left = (margins.calculateLeftPadding(LayoutDirection.Ltr) - own.first).coerceAtLeast(0.dp),
        right = (margins.calculateRightPadding(LayoutDirection.Ltr) - own.second).coerceAtLeast(0.dp),
    )
}
