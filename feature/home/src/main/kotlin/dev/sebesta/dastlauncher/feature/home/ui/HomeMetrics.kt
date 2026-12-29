package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.ui.rail.RailLayout
import dev.sebesta.dastlauncher.core.ui.rail.RailWindow
import dev.sebesta.dastlauncher.core.ui.rail.railLayout
import dev.sebesta.dastlauncher.core.ui.rail.railWindow
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import kotlin.math.max

internal class HomeMetrics(
    val layout: RailLayout,
    val windowHeight: Float,
    val usableHeight: Float,
    val leftInset: Float,
    val rightInset: Float,
    val topInset: Float,
    val bottomInset: Float,
    val topLine: Float,
    val bottomClearance: Float,
    val thumbSideClearance: Float,
    val headerMargin: Float,
    val headerGap: Float,
    val compactHeight: Boolean,
    val blockOffset: Float,
    val blockRange: BlockOffsetRange,
) {
    val columnStart: Float get() = topInset

    fun landingLift(): Int = if (compactHeight) {
        (topLine - columnStart - windowHeight * HomeTokens.LANDING_WINDOW_FRACTION).coerceAtLeast(0f).toInt()
    } else {
        0
    }

    fun sectionLandingTop(): Float {
        val restTop = (topLine - columnStart).coerceAtLeast(0f)
        if (compactHeight) return restTop
        val target = windowHeight * HomeTokens.SCRUB_LANDING_WINDOW_FRACTION - columnStart
        return max(restTop, target).coerceAtLeast(0f)
    }

    fun columnTopPadding(coversHome: Boolean): Float =
        if (coversHome) sectionLandingTop() else topLine - columnStart

    fun columnSpareHeight(listOpen: Boolean, topPadding: Float): Float =
        if (listOpen) (windowHeight - columnStart - topPadding).coerceAtLeast(0f) + landingLift() else 0f
}

@Composable
internal fun rememberHomeMetrics(
    width: Float,
    height: Float,
    entryCount: Int,
    preferences: HomePreferences,
    headerHeight: Int,
    blockOffsetDp: Float,
    hasActionButton: Boolean = true,
): HomeMetrics {
    val density = LocalDensity.current
    val window = railWindow(width, height)
    val requestedOffset = with(density) { blockOffsetDp.dp.toPx() }
    return remember(
        window,
        entryCount,
        preferences.railWidthDp,
        preferences.thumbSide,
        preferences.railLook,
        headerHeight,
        requestedOffset,
        density,
        hasActionButton,
    ) {
        homeMetrics(
            window = window,
            entryCount = entryCount,
            preferences = preferences,
            headerHeight = headerHeight,
            requestedOffset = requestedOffset,
            density = density,
            hasActionButton = hasActionButton,
        )
    }
}

internal fun homeMetrics(
    window: RailWindow,
    entryCount: Int,
    preferences: HomePreferences,
    headerHeight: Int,
    requestedOffset: Float,
    density: Density,
    hasActionButton: Boolean = true,
): HomeMetrics = with(density) {
    val compact = window.height < HomeTokens.CompactHeight.toPx()
    val usableHeight = (window.height - window.topInset - window.bottomInset).coerceAtLeast(0f)
    val headerMargin = (if (compact) HomeTokens.HeaderTopMarginCompact else HomeTokens.HeaderTopMargin).toPx()
    val headerGap = (if (compact) HomeTokens.HeaderGapCompact else HomeTokens.HeaderGap).toPx()
    val topLine = ColumnLines.topLine(
        topInset = window.topInset,
        headerMargin = headerMargin,
        headerHeight = headerHeight.toFloat(),
        headerGap = headerGap,
    )
    val bottomClearance = window.bottomInset + if (compact) 0f else HomeTokens.ActionButtonZone.toPx()
    val thumbSideClearance = if (compact && hasActionButton) HomeTokens.ActionButtonSideZone.toPx() else 0f
    val blockRange = blockRange(window.height, window.topInset, headerMargin, topLine, bottomClearance)
    val blockOffset = blockRange.clamp(requestedOffset)
    val movedTopLine = topLine + blockOffset
    val layout = railLayout(
        window = window,
        entryCount = entryCount,
        touchWidth = preferences.railWidthDp.dp,
        thumbSide = preferences.thumbSide,
        look = preferences.railLook,
    ).movableWithin(top = window.topInset, bottom = window.height - window.bottomInset)
    HomeMetrics(
        layout = layout,
        windowHeight = window.height,
        usableHeight = usableHeight,
        leftInset = window.leftInset,
        rightInset = window.rightInset,
        topInset = window.topInset,
        bottomInset = window.bottomInset,
        topLine = movedTopLine,
        bottomClearance = bottomClearance,
        thumbSideClearance = thumbSideClearance,
        headerMargin = headerMargin,
        headerGap = headerGap,
        compactHeight = compact,
        blockOffset = blockOffset,
        blockRange = blockRange,
    )
}

private fun Density.blockRange(
    windowHeight: Float,
    topInset: Float,
    headerMargin: Float,
    topLine: Float,
    bottomClearance: Float,
) = BlockOffsetRange.of(
    windowHeight = windowHeight,
    topInset = topInset,
    headerMargin = headerMargin,
    topGap = HomeTokens.BlockMinTopGap.toPx(),
    topLine = topLine,
    bottomClearance = bottomClearance,
    minRoom = HomeTokens.BlockMinRoom.toPx(),
    maxTopShare = HomeTokens.BLOCK_MAX_TOP_SHARE,
)
