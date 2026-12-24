package dev.sebesta.dastlauncher.feature.widgets.ui

import android.appwidget.AppWidgetHostView
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import dev.sebesta.dastlauncher.core.ui.LocalWidgetColumnPadding
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacement

@Composable
internal fun Modifier.widgetSides(
    placement: WidgetPlacement,
    view: AppWidgetHostView?,
    margins: PaddingValues = LocalWidgetColumnPadding.current,
): Modifier {
    val ownLeft = view?.paddingLeft ?: 0
    val ownRight = view?.paddingRight ?: 0
    if (placement.fullWidth) return pushedPastItsOwnPadding(ownLeft, ownRight)
    return with(LocalDensity.current) {
        padding(
            PaddingValues.Absolute(
                left = (margins.calculateLeftPadding(LayoutDirection.Ltr) - ownLeft.toDp()).coerceAtLeast(0.dp),
                right = (margins.calculateRightPadding(LayoutDirection.Ltr) - ownRight.toDp()).coerceAtLeast(0.dp),
            ),
        )
    }
}

private fun Modifier.pushedPastItsOwnPadding(left: Int, right: Int): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints.offset(horizontal = left + right))
    layout((placeable.width - left - right).coerceAtLeast(0), placeable.height) { placeable.place(-left, 0) }
}
