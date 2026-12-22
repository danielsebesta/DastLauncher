package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemGestures
import androidx.compose.foundation.systemGestureExclusion
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.sp
import dev.sebesta.dastlauncher.core.designsystem.focus.focusRing
import dev.sebesta.dastlauncher.core.designsystem.focus.rememberFocusRingColors
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.core.ui.input.RailKeys
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.rail.RailEntry
import dev.sebesta.dastlauncher.feature.home.rail.RailEntryKind
import dev.sebesta.dastlauncher.feature.home.rail.RailLayout
import dev.sebesta.dastlauncher.feature.home.rail.RailWave
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
internal fun AlphabetRail(
    entries: List<RailEntry>,
    layout: RailLayout,
    controller: RailController,
    committedEntry: Int,
    onJump: (Int) -> Unit,
    modifier: Modifier = Modifier,
    restVisibility: () -> Float = { 1f },
) {
    val density = LocalDensity.current
    val glyphs = rememberGlyphs(entries, layout.geometry.pitch)
    val paint = rememberRailPaint(layout.geometry.pitch)
    val railName = stringResource(R.string.home_rail_name)
    val state = railState(entries, committedEntry)
    val actions = railActions(entries.lastIndex, committedEntry, onJump)
    val strip = layout.strip
    val layoutDirection = LocalLayoutDirection.current
    val systemGestureLeft = WindowInsets.systemGestures.getLeft(density, layoutDirection)
    val systemGestureRight = WindowInsets.systemGestures.getRight(density, layoutDirection)

    Box(
        modifier = modifier
            .offset { IntOffset(strip.left.roundToInt(), strip.top.roundToInt()) }
            .size(with(density) { strip.width.toDp() }, with(density) { strip.height.toDp() })
            .systemGestureExclusion { coordinates ->
                plannedExclusionRect(coordinates, density, layout.thumbSide, systemGestureLeft, systemGestureRight)
            }
            .semantics {
                testTag = HomeTestTags.RAIL
                contentDescription = railName
                stateDescription = state.description
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = committedEntry.toFloat(),
                    range = 0f..entries.lastIndex.toFloat().coerceAtLeast(0f),
                    steps = (entries.size - 2).coerceAtLeast(0),
                )
                setProgress { target ->
                    onJump(target.roundToInt().coerceIn(0, entries.lastIndex.coerceAtLeast(0)))
                    true
                }
                customActions = actions
            }
            .onKeyEvent { event ->
                event.type == KeyEventType.KeyDown && keyJump(event.key, entries.lastIndex, committedEntry, onJump)
            }
            .focusRing(rememberFocusRingColors(onWallpaper = true))
            .focusable()
            .graphicsLayer { }
            .drawBehind {
                val visibility = max(restVisibility(), controller.strength.value)
                if (visibility > 0f) drawRail(entries, glyphs, layout, controller, committedEntry, paint, visibility)
            },
    )
}

private class Glyphs(
    val normal: List<androidx.compose.ui.text.TextLayoutResult>,
    val bold: List<androidx.compose.ui.text.TextLayoutResult>,
)

@Composable
private fun rememberGlyphs(entries: List<RailEntry>, pitch: Float): Glyphs {
    val density = LocalDensity.current
    val measurer = rememberTextMeasurer()
    val fontSize = with(density) { (railFontPx(pitch) / this.density).sp }
    val style = MaterialTheme.typography.labelLarge.copy(
        fontSize = fontSize,
        lineHeight = fontSize,
        fontWeight = FontWeight.Medium,
        platformStyle = PlatformTextStyle(includeFontPadding = false),
    )
    val cappedDensity = remember(density) { Density(density.density, 1f) }
    return remember(entries, style, cappedDensity) {
        val boldStyle = style.copy(fontWeight = FontWeight.Bold)
        Glyphs(
            normal = entries.map { measurer.measure(it.label, style, density = cappedDensity) },
            bold = entries.map { measurer.measure(it.label, boldStyle, density = cappedDensity) },
        )
    }
}

private class RailSemanticsState(val description: String)

@Composable
private fun railState(entries: List<RailEntry>, committedEntry: Int): RailSemanticsState {
    val label = entries.getOrNull(committedEntry)?.let { entryName(it) }.orEmpty()
    return RailSemanticsState(stringResource(R.string.home_rail_state, label, committedEntry + 1, entries.size))
}

@Composable
internal fun entryName(entry: RailEntry): String = when (entry.kind) {
    RailEntryKind.Favourites -> stringResource(R.string.home_rail_favourites)
    RailEntryKind.Symbols -> stringResource(R.string.home_rail_symbols)
    RailEntryKind.Settings -> stringResource(R.string.home_rail_settings)
    RailEntryKind.Section -> entry.label
}

@Composable
private fun railActions(last: Int, current: Int, onJump: (Int) -> Unit): List<CustomAccessibilityAction> {
    val previous = stringResource(R.string.home_rail_action_previous)
    val next = stringResource(R.string.home_rail_action_next)
    val first = stringResource(R.string.home_rail_action_first)
    val final = stringResource(R.string.home_rail_action_last)
    val home = stringResource(R.string.home_rail_action_home)
    return remember(previous, next, first, final, home, last, current, onJump) {
        listOf(
            CustomAccessibilityAction(previous) {
                onJump((current - 1).coerceAtLeast(0))
                true
            },
            CustomAccessibilityAction(next) {
                onJump((current + 1).coerceAtMost(last))
                true
            },
            CustomAccessibilityAction(first) {
                onJump(1.coerceAtMost(last))
                true
            },
            CustomAccessibilityAction(final) {
                onJump(last)
                true
            },
            CustomAccessibilityAction(home) {
                onJump(0)
                true
            },
        )
    }
}

private fun keyJump(key: Key, last: Int, current: Int, onJump: (Int) -> Unit): Boolean {
    val target = RailKeys.target(key, current, last) ?: return false
    onJump(target)
    return true
}

private fun DrawScope.drawRail(
    entries: List<RailEntry>,
    glyphs: Glyphs,
    layout: RailLayout,
    controller: RailController,
    committedEntry: Int,
    paint: RailPaint,
    visibility: Float,
) {
    val geometry = layout.geometry
    val strength = controller.strength.value
    val active = strength > 0f
    val highlighted = if (active) controller.selectedEntry.intValue else committedEntry
    val frame = controller.frame()
    val top = layout.strip.top
    val baseX = if (layout.thumbSide == ThumbSide.Right) size.width - paint.glyphInset else paint.glyphInset

    entries.forEachIndexed { index, entry ->
        val weight = if (active) frame.glyphWeight(index) else 0f
        val shift = if (active) frame.glyphOffset(index) else 0f
        val centerY = (if (active) frame.glyphY(index) else geometry.centerY(index)) - top
        val isHighlighted = index == highlighted
        val alpha = visibility * if (isHighlighted) 1f else RailWave.opacity(weight)
        val center = Offset(RailWave.glyphX(baseX, shift, layout.thumbSide), centerY)
        val glyphColor = if (isHighlighted) paint.accent else paint.color
        val text = if (entry.kind == RailEntryKind.Section || entry.kind == RailEntryKind.Symbols) {
            if (isHighlighted) glyphs.bold[index] else glyphs.normal[index]
        } else {
            null
        }
        drawEntry(entry, center, alpha, isHighlighted, glyphColor, paint, text)
    }
}

private fun DrawScope.drawEntry(
    entry: RailEntry,
    center: Offset,
    alpha: Float,
    highlighted: Boolean,
    glyphColor: Color,
    paint: RailPaint,
    text: androidx.compose.ui.text.TextLayoutResult?,
) {
    when (entry.kind) {
        RailEntryKind.Section, RailEntryKind.Symbols -> {
            checkNotNull(text)
            val topLeft = Offset(center.x - text.size.width / 2f, center.y - text.size.height / 2f)
            drawText(
                text,
                color = glyphColor,
                topLeft = topLeft,
                alpha = alpha,
                shadow = paint.glyphShadow(alpha),
            )
        }

        else -> {
            val shadowCenter = center + Offset(0f, paint.glyphShadowDy)
            val shadowAlpha = alpha * HomeTokens.GLYPH_SHADOW_ALPHA
            drawKindGlyph(entry, shadowCenter, Color.Black, shadowAlpha, false, paint)
            drawKindGlyph(entry, center, glyphColor, alpha, highlighted, paint)
        }
    }
}

private fun DrawScope.drawKindGlyph(
    entry: RailEntry,
    center: Offset,
    color: Color,
    alpha: Float,
    highlighted: Boolean,
    paint: RailPaint,
) {
    when (entry.kind) {
        RailEntryKind.Favourites -> drawStarGlyph(
            center,
            paint.starSize,
            color,
            alpha,
            highlighted,
            path = paint.starPath,
        )

        RailEntryKind.Settings -> drawGearGlyph(
            center,
            paint.gearSize,
            color,
            alpha,
            highlighted,
            path = paint.gearPath,
        )

        RailEntryKind.Section, RailEntryKind.Symbols -> Unit
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun AlphabetRailPreview() {
    DastLauncherTheme {
        val preview = rememberRailPreviewState()
        Box(Modifier.fillMaxSize()) {
            AlphabetRail(
                entries = preview.entries,
                layout = preview.layout,
                controller = preview.controller,
                committedEntry = 3,
                onJump = {},
            )
        }
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun AlphabetRailLeftHandPreview() {
    DastLauncherTheme {
        val preview = rememberRailPreviewState(thumbSide = ThumbSide.Left, fingerAtEntry = 8)
        Box(Modifier.fillMaxSize()) {
            AlphabetRail(
                entries = preview.entries,
                layout = preview.layout,
                controller = preview.controller,
                committedEntry = 8,
                onJump = {},
            )
        }
    }
}
