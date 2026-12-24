package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.mandatorySystemGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.model.RailSize
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.core.ui.rail.RailLayout
import dev.sebesta.dastlauncher.core.ui.rail.RailRoom
import dev.sebesta.dastlauncher.core.ui.rail.RailTokens
import dev.sebesta.dastlauncher.core.ui.rail.railGlyphHeight
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import kotlin.math.max
import kotlin.math.min

internal data class HomeWindow(
    val width: Float,
    val height: Float,
    val leftInset: Float,
    val rightInset: Float,
    val topInset: Float,
    val bottomInset: Float,
)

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

    val columnHeight: Float get() = (windowHeight - topLine).coerceAtLeast(0f)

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
    val safe = homeInsets()
    val leftInset = safe.getLeft(density, LayoutDirection.Ltr).toFloat()
    val rightInset = safe.getRight(density, LayoutDirection.Ltr).toFloat()
    val topInset = safe.getTop(density).toFloat()
    val bottomInset = max(
        safe.getBottom(density),
        WindowInsets.mandatorySystemGestures.getBottom(density),
    ).toFloat()
    val stripWidth = with(density) { preferences.railWidthDp.dp.toPx() }
    val thumbSide = preferences.thumbSide
    val requestedOffset = with(density) { blockOffsetDp.dp.toPx() }
    return remember(
        width,
        height,
        leftInset,
        rightInset,
        topInset,
        bottomInset,
        entryCount,
        stripWidth,
        thumbSide,
        preferences.railFollowsFinger,
        preferences.railSize,
        headerHeight,
        requestedOffset,
        density,
        hasActionButton,
    ) {
        homeMetrics(
            window = HomeWindow(
                width = width,
                height = height,
                leftInset = leftInset,
                rightInset = rightInset,
                topInset = topInset,
                bottomInset = bottomInset,
            ),
            entryCount = entryCount,
            stripWidth = stripWidth,
            preferences = preferences,
            headerHeight = headerHeight,
            requestedOffset = requestedOffset,
            density = density,
            hasActionButton = hasActionButton,
        )
    }
}

internal fun homeMetrics(
    window: HomeWindow,
    entryCount: Int,
    stripWidth: Float,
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
    val railBottom = window.height - window.bottomInset - HomeTokens.ActionButtonZone.toPx()
    val bottomClearance = window.bottomInset + if (compact) 0f else HomeTokens.ActionButtonZone.toPx()
    val thumbSideClearance = if (compact && hasActionButton) HomeTokens.ActionButtonSideZone.toPx() else 0f
    val blockRange = blockRange(window.height, window.topInset, headerMargin, topLine, bottomClearance)
    val blockOffset = blockRange.clamp(requestedOffset)
    val movedTopLine = topLine + blockOffset
    val follows = preferences.railFollowsFinger
    val layout = railLayout(
        window = window,
        top = if (follows) {
            railSpanTop(railBottom, window.height, usableHeight, compact)
        } else {
            window.topInset + HomeTokens.RailTopGap.toPx()
        },
        bottom = railBottom,
        entryCount = entryCount,
        stripWidth = stripWidth,
        thumbSide = preferences.thumbSide,
        size = preferences.railSize,
        room = if (follows) scrubRoom(window) else null,
    )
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

internal fun railSpanTop(railBottom: Float, windowHeight: Float, usableHeight: Float, compact: Boolean): Float {
    val span = if (compact) {
        usableHeight * HomeTokens.RAIL_SPAN_FRACTION_COMPACT
    } else {
        windowHeight * HomeTokens.RAIL_SPAN_FRACTION
    }
    return railBottom - span.coerceAtLeast(0f)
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

private fun Density.railLayout(
    window: HomeWindow,
    top: Float,
    bottom: Float,
    entryCount: Int,
    stripWidth: Float,
    thumbSide: ThumbSide,
    size: RailSize,
    room: RailRoom?,
) = RailLayout.compute(
    windowWidth = window.width,
    railTop = top,
    columnBottom = bottom,
    entryCount = entryCount,
    stripWidth = stripWidth,
    minPitch = RailTokens.MinPitch.toPx(),
    maxPitch = (if (room == null) RailTokens.MaxPitch else RailTokens.CompactMaxPitch).toPx(),
    thumbSide = thumbSide,
    leftInset = window.leftInset,
    rightInset = window.rightInset,
    glyphHeight = railGlyphHeight(size = size),
    topLimit = window.topInset,
    room = room,
    size = size,
)

private fun Density.scrubRoom(window: HomeWindow) = RailRoom(
    top = max(window.topInset, window.height * HomeTokens.SCRUB_RAIL_TOP_FRACTION),
    bottom = window.height - window.bottomInset,
    pitch = RailTokens.ScrubPitch.toPx(),
)
