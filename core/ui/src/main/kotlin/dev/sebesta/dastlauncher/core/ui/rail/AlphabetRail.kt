package dev.sebesta.dastlauncher.core.ui.rail

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.sp
import dev.sebesta.dastlauncher.core.designsystem.component.Backdrop
import dev.sebesta.dastlauncher.core.designsystem.focus.focusRing
import dev.sebesta.dastlauncher.core.designsystem.focus.rememberFocusRingColors
import dev.sebesta.dastlauncher.core.model.RailSize
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.core.ui.input.RailKeys
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun AlphabetRail(
    entries: List<RailEntry>,
    layout: RailLayout,
    controller: RailController,
    committedEntry: Int,
    speech: RailSpeech,
    onJump: (Int) -> Unit,
    modifier: Modifier = Modifier,
    stripModifier: Modifier = Modifier,
    restVisibility: () -> Float = { 1f },
    backdrop: Backdrop = Backdrop.Wallpaper,
) {
    val density = LocalDensity.current
    val dots = remember(entries, layout, density) {
        val comfortable = with(density) { layout.size.comfortablePitch.toPx() }
            .takeIf { layout.usesDots && layout.room == null }
        RailDots.of(entries.map { it.kind }, layout.geometry.pitch, comfortable ?: 0f)
    }
    val glyphs = rememberGlyphs(entries, dots.letterPitch, layout.size)
    val paint = rememberRailPaint(dots.symbolPitch, backdrop, layout.size)
    val strip = layout.strip

    Box(
        modifier = modifier
            .offset { IntOffset(strip.left.roundToInt(), strip.top.roundToInt()) }
            .size(with(density) { strip.width.toDp() }, with(density) { strip.height.toDp() })
            .then(stripModifier)
            .semantics {
                contentDescription = speech.name
                stateDescription = speech.state
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = committedEntry.toFloat(),
                    range = 0f..entries.lastIndex.toFloat().coerceAtLeast(0f),
                    steps = (entries.size - 2).coerceAtLeast(0),
                )
                setProgress { target ->
                    onJump(target.roundToInt().coerceIn(0, entries.lastIndex.coerceAtLeast(0)))
                    true
                }
                customActions = speech.actions
            }
            .onKeyEvent { event ->
                event.type == KeyEventType.KeyDown && keyJump(event.key, entries.lastIndex, committedEntry, onJump)
            }
            .focusRing(rememberFocusRingColors(onWallpaper = backdrop == Backdrop.Wallpaper))
            .focusable()
            .graphicsLayer { }
            .drawBehind {
                val visibility = max(restVisibility(), controller.strength.value)
                if (visibility >
                    0f
                ) {
                    drawRail(entries, glyphs, dots, layout, controller, committedEntry, paint, visibility)
                }
            },
    )
}

private class Glyphs(
    val normal: List<androidx.compose.ui.text.TextLayoutResult>,
    val bold: List<androidx.compose.ui.text.TextLayoutResult>,
)

@Composable
private fun rememberGlyphs(entries: List<RailEntry>, pitch: Float, size: RailSize): Glyphs {
    val density = LocalDensity.current
    val measurer = rememberTextMeasurer()
    val fontSize = with(density) { (railFontPx(pitch, size) / this.density).sp }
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

private fun keyJump(key: Key, last: Int, current: Int, onJump: (Int) -> Unit): Boolean {
    val target = RailKeys.target(key, current, last) ?: return false
    onJump(target)
    return true
}

private fun DrawScope.drawRail(
    entries: List<RailEntry>,
    glyphs: Glyphs,
    dots: RailDots,
    layout: RailLayout,
    controller: RailController,
    committedEntry: Int,
    paint: RailPaint,
    visibility: Float,
) {
    val strength = controller.strength.value
    val active = strength != 0f
    val scrubbing = strength > 0f
    val frame = controller.frame()
    val top = layout.strip.top
    val drop = controller.railDrop()
    val baseX = if (layout.thumbSide == ThumbSide.Right) size.width - paint.glyphInset else paint.glyphInset

    entries.forEachIndexed { index, entry ->
        val shift = if (active) frame.glyphOffset(index) else 0f
        val centerY = frame.glyphY(index) - top + drop
        val isCurrent = index == if (scrubbing) controller.selectedEntry.intValue else committedEntry
        val isHighlighted = !scrubbing && isCurrent
        val center = Offset(baseX + layout.thumbSide.inwardSign * shift, centerY)
        val glyphColor = if (isCurrent) paint.accent else paint.color
        if (dots.isDot(index)) {
            drawDot(center, visibility, isHighlighted, glyphColor, paint)
            return@forEachIndexed
        }
        val text = if (entry.kind == RailEntryKind.Section || entry.kind == RailEntryKind.Symbols) {
            if (isHighlighted) glyphs.bold[index] else glyphs.normal[index]
        } else {
            null
        }
        drawEntry(entry, center, visibility, isHighlighted, glyphColor, paint, text)
    }
}

private fun DrawScope.drawDot(
    center: Offset,
    alpha: Float,
    highlighted: Boolean,
    color: Color,
    paint: RailPaint,
) {
    val radius = if (highlighted) paint.dotRadius * RailTokens.CURRENT_DOT_STRETCH else paint.dotRadius
    drawCircle(Color.Black, radius, center + Offset(0f, paint.glyphShadowDy), alpha * paint.shadowAlpha)
    drawCircle(color, radius, center, alpha)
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
            val shadowAlpha = alpha * paint.shadowAlpha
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
