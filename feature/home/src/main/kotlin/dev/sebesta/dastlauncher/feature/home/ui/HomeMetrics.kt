package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.mandatorySystemGestures
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import dev.sebesta.dastlauncher.feature.home.rail.RailLayout
import kotlin.math.max
import kotlin.math.min

/**
 * The window's size and the system insets it keeps clear, in pixels.
 *
 * @property leftInset the system bar or display cutout on the left edge. In landscape with three-button navigation,
 *   or beside a side cutout, it is not zero, and the rail and the rows have to stay clear of it.
 * @property rightInset the same on the right edge.
 * @property topInset the status bar.
 * @property bottomInset the navigation bar or gesture area.
 */
internal data class HomeWindow(
    val width: Float,
    val height: Float,
    val leftInset: Float,
    val rightInset: Float,
    val topInset: Float,
    val bottomInset: Float,
)

/**
 * The window measurements the column and the rail share, in pixels.
 *
 * @property leftInset the system bar or cutout on the left edge: no row and no rail glyph goes left of it.
 * @property rightInset the same on the right edge.
 * @property topLine where the column's content starts, in window coordinates: right under the measured header (spec
 *   rule 3, design brief section 1).
 * @property bottomInset the navigation bar or gesture area at the bottom.
 * @property bottomClearance the bottom zone the rail and the moved favourites block stay above: [bottomInset] plus
 *   the Dast Button's
 *   zone. In a window of [compactHeight] the zone would take a quarter of the height from every row, so the rows
 *   stop at [bottomInset] and keep [thumbSideClearance] free beside the button instead.
 * @property thumbSideClearance how much room the rows leave on the thumb side so they never pass under the Dast
 *   Button; zero unless [compactHeight] and the button is shown.
 * @property headerMargin how far the header starts under the status bar.
 * @property headerGap the free space between the header and the column's first item.
 * @property compactHeight a short window, such as a phone in landscape: the margins around the header shrink and the
 *   bottom zone gives way, so the favourites keep room to show and scroll.
 * @property blockOffset how far the header and [topLine] were moved down from their default place.
 * @property blockRange how far [blockOffset] may go in this window.
 */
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
    /** Where the scrolling column's top edge is: under the status bar. */
    val columnStart: Float get() = topInset

    val columnHeight: Float get() = (windowHeight - topLine).coerceAtLeast(0f)

    /**
     * How far past the top line a jumped-to section is scrolled so that, in a short window, it lands in the upper
     * part of the screen and not at the tall header's old place; zero in a tall window.
     */
    fun landingLift(): Int = if (compactHeight) {
        (topLine - columnStart - windowHeight * HomeTokens.LANDING_WINDOW_FRACTION).coerceAtLeast(0f).toInt()
    } else {
        0
    }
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
    // The side insets matter in landscape: a three-button navigation bar or a side display cutout sits there, and the
    // rail and the rows would otherwise be drawn under it. They are read as the physical edges, because home lays the
    // thumb side out left to right whatever the language is.
    val leftInset = WindowInsets.safeDrawing.getLeft(density, LayoutDirection.Ltr).toFloat()
    val rightInset = WindowInsets.safeDrawing.getRight(density, LayoutDirection.Ltr).toFloat()
    val topInset = WindowInsets.safeDrawing.getTop(density).toFloat()
    val bottomInset = max(
        WindowInsets.safeDrawing.getBottom(density),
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

/**
 * Everything home measures from the window, without reading the insets itself, so the rail's place and the column's
 * lines can be tested on their own.
 *
 * @param requestedOffset the block offset home is drawing, in pixels, which [HomeMetrics.blockRange] clamps.
 * @param hasActionButton whether the Dast Button is shown in the thumb corner.
 */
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
    // The rail shares the thumb corner with the button, so it always ends above it (design brief section 1).
    val railBottom = window.height - window.bottomInset - HomeTokens.ActionButtonZone.toPx()
    val bottomClearance = window.bottomInset + if (compact) 0f else HomeTokens.ActionButtonZone.toPx()
    val thumbSideClearance = if (compact && hasActionButton) HomeTokens.ActionButtonSideZone.toPx() else 0f
    val blockRange = blockRange(window.height, window.topInset, headerMargin, topLine, bottomClearance)
    val blockOffset = blockRange.clamp(requestedOffset)
    // The header and the column's top line move as one (spec rule 3). The rail does not: it is a shorter strip
    // anchored above the Dast Button, so a taller clock or glance never stretches or shrinks it, and the app
    // list keeps the full window height behind the header (maintainer, 2026-12-17).
    val movedTopLine = topLine + blockOffset
    val layout = railLayout(
        window = window,
        top = railSpanTop(railBottom = railBottom, usableHeight = usableHeight),
        bottom = railBottom,
        entryCount = entryCount,
        stripWidth = stripWidth,
        thumbSide = preferences.thumbSide,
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

/**
 * Where the rail's span starts: [HomeTokens.RAIL_SPAN_FRACTION] of the usable height above [railBottom], whatever
 * the header, clock or glance above it measures. On a short window the minimum pitch grows the rail upward from
 * [railBottom] instead of squeezing the letters together (RailLayout.compute).
 */
internal fun railSpanTop(railBottom: Float, usableHeight: Float): Float =
    railBottom - usableHeight.coerceAtLeast(0f) * HomeTokens.RAIL_SPAN_FRACTION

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
) = RailLayout.compute(
    windowWidth = window.width,
    railTop = top,
    columnBottom = bottom,
    entryCount = entryCount,
    stripWidth = stripWidth,
    minPitch = HomeTokens.MinPitch.toPx(),
    maxPitch = HomeTokens.MaxPitch.toPx(),
    thumbSide = thumbSide,
    leftInset = window.leftInset,
    rightInset = window.rightInset,
    glyphHeight = railGlyphHeight(),
)

/** The tallest glyph the rail draws: a letter at the largest font scale the rail follows, or the star and gear. */
internal fun Density.railGlyphHeight(): Float = maxOf(
    // The letters follow the font scale only up to the rail's cap, as the glyphs themselves are measured.
    HomeTokens.GlyphFontSize.value * min(fontScale, HomeTokens.MAX_GLYPH_FONT_SCALE) * density,
    HomeTokens.StarGlyphSize.toPx(),
    HomeTokens.GearGlyphSize.toPx(),
)
