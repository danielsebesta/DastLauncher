package dev.sebesta.dastlauncher.core.ui.rail

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.mandatorySystemGestures
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.model.RailLook
import dev.sebesta.dastlauncher.core.model.ThumbSide
import kotlin.math.max

data class RailWindow(
    val width: Float,
    val height: Float,
    val leftInset: Float,
    val rightInset: Float,
    val topInset: Float,
    val bottomInset: Float,
)

@Composable
fun railWindow(width: Float, height: Float): RailWindow {
    val density = LocalDensity.current
    val safe = WindowInsets.systemBars.union(WindowInsets.displayCutout)
    return RailWindow(
        width = width,
        height = height,
        leftInset = safe.getLeft(density, LayoutDirection.Ltr).toFloat(),
        rightInset = safe.getRight(density, LayoutDirection.Ltr).toFloat(),
        topInset = safe.getTop(density).toFloat(),
        bottomInset = max(
            safe.getBottom(density),
            WindowInsets.mandatorySystemGestures.getBottom(density),
        ).toFloat(),
    )
}

fun Density.railLayout(
    window: RailWindow,
    entryCount: Int,
    touchWidth: Dp,
    thumbSide: ThumbSide,
    look: RailLook,
): RailLayout {
    val short = window.height < RailTokens.ShortWindowHeight.toPx()
    return RailLayout.compute(
        windowWidth = window.width,
        top = window.topInset + (if (short) 0.dp else RailTokens.TopGap).toPx(),
        bottom = window.height - window.bottomInset - RailTokens.BottomZone.toPx(),
        entryCount = entryCount,
        stripWidth = touchWidth.toPx(),
        closestPitch = closestRailPitch(look),
        widestPitch = RailTokens.MaxPitch.toPx(),
        thumbSide = thumbSide,
        leftInset = window.leftInset,
        rightInset = window.rightInset,
        look = look,
        travelTop = window.topInset,
        travelBottom = window.height - window.bottomInset,
    )
}
