package dev.sebesta.dastlauncher.core.ui.launch

import androidx.compose.ui.geometry.Rect

fun LaunchIcons.iconInRow(target: Any, row: Rect): Rect? = placed.asReversed().firstNotNullOfOrNull { icon ->
    icon.takeIf { it.target == target }
        ?.visibleScreenBounds()
        ?.takeIf { it.center.y in row.top..row.bottom }
}
