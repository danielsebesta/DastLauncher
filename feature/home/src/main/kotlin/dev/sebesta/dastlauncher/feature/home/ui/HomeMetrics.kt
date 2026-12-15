package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.mandatorySystemGestures
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import dev.sebesta.dastlauncher.feature.home.rail.RailLayout
import kotlin.math.max

/**
 * The window measurements the column and the rail share, in pixels.
 *
 * @property topLine where the column's content starts, in window coordinates: right under the measured header (spec
 *   rule 3, design brief section 1).
 * @property bottomInset the navigation bar or gesture area at the bottom.
 * @property bottomClearance [bottomInset] plus the bottom buttons' zones: no list content ends below it.
 * @property blockOffset how far the header and [topLine] were moved down from their default place.
 * @property blockRange how far [blockOffset] may go in this window.
 */
internal class HomeMetrics(
    val layout: RailLayout,
    val windowHeight: Float,
    val usableHeight: Float,
    val topInset: Float,
    val bottomInset: Float,
    val topLine: Float,
    val bottomClearance: Float,
    val blockOffset: Float,
    val blockRange: BlockOffsetRange,
) {
    /** Where the scrolling column's top edge is: under the status bar. */
    val columnStart: Float get() = topInset

    val columnHeight: Float get() = (windowHeight - topLine).coerceAtLeast(0f)
}

@Composable
internal fun rememberHomeMetrics(
    width: Float,
    height: Float,
    entryCount: Int,
    preferences: HomePreferences,
    headerHeight: Int,
    blockOffsetDp: Float,
): HomeMetrics {
    val density = LocalDensity.current
    val topInset = WindowInsets.safeDrawing.getTop(density).toFloat()
    val bottomInset = max(
        WindowInsets.safeDrawing.getBottom(density),
        WindowInsets.mandatorySystemGestures.getBottom(density),
    ).toFloat()
    val stripWidth = with(density) { preferences.railWidthDp.dp.toPx() }
    val thumbSide = preferences.thumbSide
    val cornerActionEnabled = preferences.cornerActionEnabled
    val requestedOffset = with(density) { blockOffsetDp.dp.toPx() }
    return remember(
        width,
        height,
        topInset,
        bottomInset,
        entryCount,
        stripWidth,
        thumbSide,
        cornerActionEnabled,
        headerHeight,
        requestedOffset,
        density,
    ) {
        val usableHeight = (height - topInset - bottomInset).coerceAtLeast(0f)
        val topLine = with(density) {
            ColumnLines.topLine(
                topInset = topInset,
                headerMargin = HomeTokens.HeaderTopMargin.toPx(),
                headerHeight = headerHeight.toFloat(),
                headerGap = HomeTokens.HeaderGap.toPx(),
            )
        }
        val bottomClearance = bottomInset + density.bottomButtonsZone(cornerActionEnabled)
        val blockRange = density.blockRange(height, topInset, topLine, bottomClearance)
        val blockOffset = blockRange.clamp(requestedOffset)
        // The header, the column's top line and the rail that starts on it move as one (spec rule 3).
        val movedTopLine = topLine + blockOffset
        val layout = density.railLayout(
            width = width,
            top = movedTopLine,
            // The rail ends above the action button (design brief section 1).
            bottom = height - bottomClearance,
            entryCount = entryCount,
            stripWidth = stripWidth,
            thumbSide = thumbSide,
        )
        HomeMetrics(
            layout = layout,
            windowHeight = height,
            usableHeight = usableHeight,
            topInset = topInset,
            bottomInset = bottomInset,
            topLine = movedTopLine,
            bottomClearance = bottomClearance,
            blockOffset = blockOffset,
            blockRange = blockRange,
        )
    }
}

/** The zones the bottom corner buttons keep free: the action button's, plus the corner button's while it shows. */
private fun Density.bottomButtonsZone(cornerActionEnabled: Boolean): Float {
    val corner = if (cornerActionEnabled) HomeTokens.CornerActionZone.toPx() else 0f
    return HomeTokens.ActionButtonZone.toPx() + corner
}

private fun Density.blockRange(windowHeight: Float, topInset: Float, topLine: Float, bottomClearance: Float) =
    BlockOffsetRange.of(
        windowHeight = windowHeight,
        topInset = topInset,
        headerMargin = HomeTokens.HeaderTopMargin.toPx(),
        topGap = HomeTokens.BlockMinTopGap.toPx(),
        topLine = topLine,
        bottomClearance = bottomClearance,
        minRoom = HomeTokens.BlockMinRoom.toPx(),
        maxTopShare = HomeTokens.BLOCK_MAX_TOP_SHARE,
    )

private fun Density.railLayout(
    width: Float,
    top: Float,
    bottom: Float,
    entryCount: Int,
    stripWidth: Float,
    thumbSide: ThumbSide,
) = RailLayout.compute(
    windowWidth = width,
    railTop = top,
    columnBottom = bottom,
    entryCount = entryCount,
    stripWidth = stripWidth,
    minPitch = HomeTokens.MinPitch.toPx(),
    maxPitch = HomeTokens.MaxPitch.toPx(),
    thumbSide = thumbSide,
)
