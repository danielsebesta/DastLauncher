package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

@Composable
internal fun ComesFromRow(
    rowIcon: () -> Rect?,
    settled: () -> Float,
    modifier: Modifier = Modifier,
    header: @Composable () -> Unit,
) {
    val place = remember { arrayOfNulls<LayoutCoordinates>(1) }
    val iconInset = with(LocalDensity.current) { (Spacing.Large + Sizes.AppIcon / 2).toPx() }
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Box(modifier.onPlaced { place[0] = it }) {
        Box(
            Modifier.graphicsLayer {
                val away = 1f - settled()
                val from = rowIcon().takeIf { away > 0f }?.center ?: return@graphicsLayer
                val at = place[0]?.takeIf { it.isAttached } ?: return@graphicsLayer
                val icon = Offset(if (rtl) size.width - iconInset else iconInset, size.height / 2f)
                val travel = (from - at.localToScreen(icon)) * away
                translationX = travel.x
                translationY = travel.y
            },
        ) { header() }
    }
}
