package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.systemGestureExclusion
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.data.ThumbSide
import dev.sebesta.dastlauncher.feature.home.rail.GestureExclusionPlanner
import dev.sebesta.dastlauncher.feature.home.rail.PxRect
import dev.sebesta.dastlauncher.feature.home.rail.RailEntry
import dev.sebesta.dastlauncher.feature.home.rail.RailEntryKind
import dev.sebesta.dastlauncher.feature.home.rail.RailLayout
import dev.sebesta.dastlauncher.feature.home.rail.RailWave
import dev.sebesta.dastlauncher.feature.home.rail.WaveReach
import kotlin.math.min
import kotlin.math.roundToInt

private const val PAGE_STEP = 5

/**
 * The alphabet rail: draws the glyphs and the wave, shields its strip from the back gesture and describes itself to
 * accessibility services as a slider. It takes no touches itself; the home touch arbiter feeds the [controller].
 *
 * @param committedEntry the entry the list layer is showing, which is what the slider reports and what rests bold.
 * @param exclusionLimit the most vertical extent the system will shield, or null when it applies no limit.
 */
@Composable
internal fun AlphabetRail(
    entries: List<RailEntry>,
    layout: RailLayout,
    controller: RailController,
    committedEntry: Int,
    exclusionLimit: Float?,
    onJump: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val glyphs = rememberGlyphs(entries)
    val color = onWallpaper()
    val waveReach = rememberWaveReach()
    val railName = stringResource(R.string.home_rail_name)
    val state = railState(entries, committedEntry)
    val actions = railActions(entries.lastIndex, committedEntry, onJump)
    val strip = layout.strip
    val glyphInset = with(density) { HomeTokens.GlyphEdgeInset.toPx() }
    val homeGlyphSize = with(density) { HomeTokens.HomeGlyphSize.toPx() }
    val dotRadius = with(density) { HomeTokens.DotRadius.toPx() }
    val thinPitch = with(density) { HomeTokens.ThinningPitch.toPx() }

    Box(
        modifier = modifier
            .offset { IntOffset(strip.left.roundToInt(), strip.top.roundToInt()) }
            .size(with(density) { strip.width.toDp() }, with(density) { strip.height.toDp() })
            .systemGestureExclusion { coordinates ->
                val whole = PxRect(0f, 0f, coordinates.size.width.toFloat(), coordinates.size.height.toFloat())
                val planned = GestureExclusionPlanner.plan(whole, exclusionLimit)
                Rect(planned.left, planned.top, planned.right, planned.bottom)
            }
            .semantics {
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
            .focusable()
            .drawBehind {
                drawRail(
                    entries = entries,
                    glyphs = glyphs,
                    layout = layout,
                    controller = controller,
                    committedEntry = committedEntry,
                    color = color,
                    waveReach = waveReach,
                    glyphInset = glyphInset,
                    homeGlyphSize = homeGlyphSize,
                    dotRadius = dotRadius,
                    thinned = layout.geometry.pitch < thinPitch,
                )
            },
    )
}

private class Glyphs(
    val normal: List<androidx.compose.ui.text.TextLayoutResult>,
    val bold: List<androidx.compose.ui.text.TextLayoutResult>,
)

@Composable
private fun rememberGlyphs(entries: List<RailEntry>): Glyphs {
    val density = LocalDensity.current
    val measurer = rememberTextMeasurer()
    val style = MaterialTheme.typography.labelMedium
    // The rail is not text to be read at length: the bubble and the accessibility state carry the full font scale.
    val cappedDensity = remember(density) {
        Density(density.density, min(density.fontScale, HomeTokens.MAX_GLYPH_FONT_SCALE))
    }
    return remember(entries, style, cappedDensity) {
        val boldStyle = style.copy(fontWeight = FontWeight.Bold)
        Glyphs(
            normal = entries.map { measurer.measure(it.label, style, density = cappedDensity) },
            bold = entries.map { measurer.measure(it.label, boldStyle, density = cappedDensity) },
        )
    }
}

@Composable
private fun rememberWaveReach(): WaveReach {
    val density = LocalDensity.current
    return remember(density) {
        with(density) {
            WaveReach(
                base = HomeTokens.WaveBase.toPx(),
                deadZone = HomeTokens.WaveDeadZone.toPx(),
                cap = HomeTokens.WaveCap.toPx(),
            )
        }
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
    RailEntryKind.Home -> stringResource(R.string.home_rail_home)
    RailEntryKind.Symbols -> stringResource(R.string.home_rail_symbols)
    RailEntryKind.Section -> entry.label
}

@Composable
private fun railActions(last: Int, current: Int, onJump: (Int) -> Unit): List<CustomAccessibilityAction> {
    val previous = stringResource(R.string.home_rail_action_previous)
    val next = stringResource(R.string.home_rail_action_next)
    val first = stringResource(R.string.home_rail_action_first)
    val final = stringResource(R.string.home_rail_action_last)
    val home = stringResource(R.string.home_rail_action_home)
    return listOf(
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

private fun keyJump(key: Key, last: Int, current: Int, onJump: (Int) -> Unit): Boolean {
    val target = when (key) {
        Key.DirectionUp -> current - 1
        Key.DirectionDown -> current + 1
        Key.PageUp -> current - PAGE_STEP
        Key.PageDown -> current + PAGE_STEP
        Key.MoveHome -> 0
        Key.MoveEnd -> last
        else -> return false
    }
    onJump(target.coerceIn(0, last.coerceAtLeast(0)))
    return true
}

private fun DrawScope.drawRail(
    entries: List<RailEntry>,
    glyphs: Glyphs,
    layout: RailLayout,
    controller: RailController,
    committedEntry: Int,
    color: Color,
    waveReach: WaveReach,
    glyphInset: Float,
    homeGlyphSize: Float,
    dotRadius: Float,
    thinned: Boolean,
) {
    val geometry = layout.geometry
    val strength = controller.strength.value
    val active = strength > 0f
    val highlighted = if (active) controller.selectedEntry.intValue else committedEntry
    val waveOn = !controller.reducedMotion
    val finger = controller.fingerY.floatValue - layout.strip.top
    val reach = waveReach.at(controller.edgeDistance.floatValue)
    val inward = layout.thumbSide.inwardSign
    val baseX = if (layout.thumbSide == ThumbSide.Right) size.width - glyphInset else glyphInset

    entries.forEachIndexed { index, entry ->
        val centerY = geometry.centerY(index) - layout.strip.top
        val weight = if (waveOn && active) RailWave.weight(centerY - finger, geometry.pitch) * strength else 0f
        val centerX = baseX + inward * reach * weight
        val isHighlighted = index == highlighted
        val alpha = when {
            isHighlighted -> 1f
            waveOn -> RailWave.opacity(weight)
            else -> RailWave.REST_OPACITY
        }
        when {
            entry.kind == RailEntryKind.Home -> drawHomeGlyph(Offset(centerX, centerY), homeGlyphSize, color, alpha)

            thinned && index % 2 == 1 && !isHighlighted ->
                drawCircle(color, dotRadius, Offset(centerX, centerY), alpha)

            else -> {
                val text = if (isHighlighted) glyphs.bold[index] else glyphs.normal[index]
                val topLeft = Offset(centerX - text.size.width / 2f, centerY - text.size.height / 2f)
                drawText(text, color = color, topLeft = topLeft, alpha = alpha)
            }
        }
    }
}

internal fun DrawScope.drawHomeGlyph(center: Offset, size: Float, color: Color, alpha: Float) {
    val half = size / 2f
    val roof = Path().apply {
        moveTo(center.x - half, center.y - half * HOUSE_ROOF_SHARE)
        lineTo(center.x, center.y - half)
        lineTo(center.x + half, center.y - half * HOUSE_ROOF_SHARE)
        close()
    }
    drawPath(roof, color, alpha)
    drawRect(
        color = color,
        topLeft = Offset(center.x - half * HOUSE_BODY_SHARE, center.y - half * HOUSE_ROOF_SHARE),
        size = Size(half * 2f * HOUSE_BODY_SHARE, half * (1f + HOUSE_ROOF_SHARE)),
        alpha = alpha,
    )
}

private const val HOUSE_ROOF_SHARE = 0.1f
private const val HOUSE_BODY_SHARE = 0.7f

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
                exclusionLimit = null,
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
                exclusionLimit = null,
                onJump = {},
            )
        }
    }
}
