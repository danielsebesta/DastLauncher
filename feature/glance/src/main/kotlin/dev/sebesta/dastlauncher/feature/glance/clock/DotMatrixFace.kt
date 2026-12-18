package dev.sebesta.dastlauncher.feature.glance.clock

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.IntState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.motion.ExpressiveMotion
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.glance.DotMatrixClockOptions
import kotlinx.coroutines.delay
import java.util.Calendar
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * The time as a matrix of lit dots, drawn from [DotMatrixGlyphs] in the draw phase only.
 *
 * The dots use the same monochrome ink as the text clock styles. There is no background, outline or glow, so the
 * style reads as a font drawn straight on the wallpaper. Brightness scales the dots' opacity.
 *
 * A minute change springs the dots that differ: each dot's alpha (and a little of its radius) runs on the
 * expressive effects spring from the old pattern to the new one, and a change that lands mid-spring retargets from
 * where the dots are instead of queueing. Reduced motion swaps the pattern at once. Nothing here recomposes per
 * frame or per second: the spring and the seconds are state read inside the canvas, so they invalidate the draw
 * alone, and without seconds nothing updates between minutes at all.
 *
 * The matrix is as tall as the large clock step and as wide as that makes it, capped by the width it is given, so
 * a 200 % font or a narrow display shrinks the cells instead of clipping the last digit. Seconds and the date
 * ride in the same dots at a smaller cell, below and beside the minutes rather than stretching the time's width.
 *
 * @param dateDots the numeric date to draw under the time when [DotMatrixClockOptions.showDate] is on, in the
 *   locale's own order; empty draws no date whatever the option says, as in the style tile.
 */
@Composable
internal fun DotMatrixFace(
    parts: ClockParts,
    ink: ClockInk,
    size: ClockSize,
    options: DotMatrixClockOptions,
    dateDots: String,
    modifier: Modifier = Modifier,
    secondOverride: Int? = null,
) {
    val shown = options.normalized()
    val text = parts.hours + ":" + parts.minutes.orEmpty()
    val showDate = shown.showDate && dateDots.isNotEmpty()
    ExpressiveMotion {
        DotMatrixCanvas(
            text = text,
            ink = ink,
            clockSize = size,
            options = shown,
            dateDots = if (showDate) dateDots else "",
            modifier = modifier,
            secondOverride = secondOverride,
        )
    }
}

@Composable
private fun DotMatrixCanvas(
    text: String,
    ink: ClockInk,
    clockSize: ClockSize,
    options: DotMatrixClockOptions,
    dateDots: String,
    modifier: Modifier = Modifier,
    secondOverride: Int? = null,
) {
    val reducedMotion = DastTheme.reducedMotion
    val effectsSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val fastEffectsSpec = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    val main = rememberAnimatedPattern(text, reducedMotion, effectsSpec)
    val seconds = rememberAnimatedSeconds(options.showSeconds, reducedMotion, fastEffectsSpec, secondOverride)
    val density = LocalDensity.current
    val preferredHeight = with(density) {
        clockTextStyle(clockSize, ClockStep.Large, ClockWeight.Heavy).fontSize.toDp() * HEIGHT_SHARE
    }
    val preferredCellPx = with(density) { preferredHeight.toPx() / DotMatrixGlyphs.ROWS }
    val mainColumns = DotMatrixGlyphs.columnsOf(text)
    val secondsColumns = if (options.showSeconds) {
        DotMatrixGlyphs.columnsOf(secondsText(0)) * SECONDS_SCALE + SECONDS_GAP_COLUMNS
    } else {
        0f
    }
    val dateColumns = DotMatrixGlyphs.columnsOf(dateDots)
    val dateGap = if (dateDots.isEmpty()) 0.dp else Spacing.Small
    val contentColumns = maxOf(mainColumns + secondsColumns, dateColumns * DATE_SCALE)
    val contentRows = DotMatrixGlyphs.ROWS * (1f + if (dateDots.isEmpty()) 0f else DATE_SCALE)

    Canvas(
        modifier = modifier.layout { measurable, constraints ->
            val dateGapPx = dateGap.toPx()
            val availableCellWidth = constraints.maxWidth.toFloat() / contentColumns
            val availableCellHeight = if (constraints.hasBoundedHeight) {
                (constraints.maxHeight.toFloat() - dateGapPx).coerceAtLeast(0f) / contentRows
            } else {
                Float.POSITIVE_INFINITY
            }
            val cellPx = min(preferredCellPx, min(availableCellWidth, availableCellHeight))
            val width = (cellPx * contentColumns).roundToInt().coerceIn(
                constraints.minWidth,
                constraints.maxWidth,
            )
            val height = (cellPx * contentRows + dateGapPx).roundToInt().coerceIn(
                constraints.minHeight,
                constraints.maxHeight,
            )
            val placeable = measurable.measure(androidx.compose.ui.unit.Constraints.fixed(width, height))
            layout(width, height) {
                placeable.place(0, 0)
            }
        },
    ) {
        val cellPx = min(
            preferredCellPx,
            min(size.width / contentColumns, (size.height - dateGap.toPx()) / contentRows),
        )
        drawDotMatrix(main, seconds, mainColumns, cellPx, dateDots, dateGap, ink, options)
    }
}

private data class AnimatedPattern(
    val text: String,
    val leaving: List<List<Boolean>>?,
    val progress: Animatable<Float, AnimationVector1D>,
)

@Composable
private fun rememberAnimatedPattern(
    text: String,
    reducedMotion: Boolean,
    effectsSpec: FiniteAnimationSpec<Float>,
): AnimatedPattern {
    var leaving by remember { mutableStateOf<List<List<Boolean>>?>(null) }
    var target by remember { mutableStateOf(text) }
    val progress = remember { Animatable(1f) }
    LaunchedEffect(text, reducedMotion) {
        if (reducedMotion) {
            leaving = null
            target = text
            progress.snapTo(1f)
            return@LaunchedEffect
        }
        if (text == target) return@LaunchedEffect
        leaving = DotMatrixGlyphs.patternOf(target)
        target = text
        if (progress.value >= 1f) progress.snapTo(0f)
        progress.animateTo(1f, effectsSpec)
        leaving = null
    }
    return AnimatedPattern(target, leaving, progress)
}

private data class AnimatedSeconds(
    val value: IntState,
    val leaving: List<List<Boolean>>?,
    val progress: Animatable<Float, AnimationVector1D>,
)

@Composable
private fun rememberAnimatedSeconds(
    showSeconds: Boolean,
    reducedMotion: Boolean,
    effectsSpec: FiniteAnimationSpec<Float>,
    secondOverride: Int?,
): AnimatedSeconds {
    val seconds = remember(secondOverride) { mutableIntStateOf(secondOverride ?: currentSecond()) }
    var leaving by remember { mutableStateOf<List<List<Boolean>>?>(null) }
    val progress = remember { Animatable(1f) }
    LaunchedEffect(showSeconds, reducedMotion, secondOverride) {
        if (!showSeconds) {
            leaving = null
            progress.snapTo(1f)
            return@LaunchedEffect
        }
        if (secondOverride != null) {
            seconds.intValue = secondOverride
            leaving = null
            progress.snapTo(1f)
            return@LaunchedEffect
        }
        seconds.intValue = currentSecond()
        if (reducedMotion) {
            leaving = null
            progress.snapTo(1f)
        }
        while (true) {
            delay(millisToNextSecond())
            val next = currentSecond()
            if (next == seconds.intValue) continue
            if (reducedMotion) {
                leaving = null
                seconds.intValue = next
                progress.snapTo(1f)
            } else {
                leaving = DotMatrixGlyphs.patternOf(secondsText(seconds.intValue))
                seconds.intValue = next
                if (progress.value >= 1f) progress.snapTo(0f)
                progress.animateTo(1f, effectsSpec)
                leaving = null
            }
        }
    }
    return AnimatedSeconds(seconds, leaving, progress)
}

private fun DrawScope.drawDotMatrix(
    main: AnimatedPattern,
    seconds: AnimatedSeconds,
    mainColumns: Int,
    cellPx: Float,
    dateDots: String,
    dateGap: Dp,
    ink: ClockInk,
    options: DotMatrixClockOptions,
) {
    drawPattern(
        DotMatrixGlyphs.patternOf(main.text),
        main.leaving,
        main.progress.value,
        Offset.Zero,
        cellPx,
        ink,
        options,
    )
    if (options.showSeconds) drawSeconds(seconds, mainColumns, cellPx, ink, options)
    if (dateDots.isNotEmpty()) drawDate(dateDots, cellPx, dateGap, ink, options)
}

private fun DrawScope.drawSeconds(
    seconds: AnimatedSeconds,
    mainColumns: Int,
    cellPx: Float,
    ink: ClockInk,
    options: DotMatrixClockOptions,
) {
    val secondsCellPx = cellPx * SECONDS_SCALE
    drawPattern(
        pattern = DotMatrixGlyphs.patternOf(secondsText(seconds.value.intValue)),
        leaving = seconds.leaving,
        progress = seconds.progress.value,
        origin = Offset(
            x = (mainColumns + SECONDS_GAP_COLUMNS) * cellPx,
            y = (DotMatrixGlyphs.ROWS * cellPx) - (DotMatrixGlyphs.ROWS * secondsCellPx),
        ),
        cellPx = secondsCellPx,
        ink = ink,
        options = options,
        litAlpha = SECONDS_ALPHA,
    )
}

private fun DrawScope.drawDate(
    dateDots: String,
    cellPx: Float,
    dateGap: Dp,
    ink: ClockInk,
    options: DotMatrixClockOptions,
) {
    val dateCellPx = cellPx * DATE_SCALE
    drawPattern(
        pattern = DotMatrixGlyphs.patternOf(dateDots),
        leaving = null,
        progress = 1f,
        origin = Offset(0f, DotMatrixGlyphs.ROWS * cellPx + dateGap.toPx()),
        cellPx = dateCellPx,
        ink = ink,
        options = options,
        litAlpha = DATE_ALPHA,
    )
}

/**
 * One pattern of monochrome dots at [origin] with nothing behind them, and a
 * dot the spring is moving between the two at the alpha and radius its progress gives it. [leaving] is the pattern
 * being left, or null when the spring has settled; a column count that differs (an hour gaining a digit) leaves
 * the extra columns to fade in from nothing.
 */
private fun DrawScope.drawPattern(
    pattern: List<List<Boolean>>,
    leaving: List<List<Boolean>>?,
    progress: Float,
    origin: Offset,
    cellPx: Float,
    ink: ClockInk,
    options: DotMatrixClockOptions,
    litAlpha: Float = 1f,
) {
    val brightness = options.brightnessPercent / 100f
    val fullRadius = cellPx / 2f * (options.dotSizePercent / 100f)
    pattern.forEachIndexed { row, columns ->
        columns.forEachIndexed { column, lit ->
            val wasLit = leaving?.getOrNull(row)?.getOrNull(column) ?: lit
            val share = when {
                wasLit == lit -> if (lit) 1f else 0f
                lit -> progress
                else -> 1f - progress
            }.coerceIn(0f, 1f)
            val center = Offset(
                x = origin.x + (column + 0.5f) * cellPx,
                y = origin.y + (row + 0.5f) * cellPx,
            )
            if (share > 0f) {
                val alpha = share * brightness * litAlpha
                drawCircle(
                    color = ink.primary.copy(alpha = alpha),
                    radius = fullRadius * (RADIUS_FLOOR + (1f - RADIUS_FLOOR) * share),
                    center = center,
                )
            }
        }
    }
}

private fun secondsText(second: Int): String = ":" + second.toString().padStart(2, '0')

private fun currentSecond(): Int = Calendar.getInstance().get(Calendar.SECOND)

private fun millisToNextSecond(): Long = MILLIS_PER_SECOND - (System.currentTimeMillis() % MILLIS_PER_SECOND) + 1

/** The matrix height against the large clock step's font size, so the dots sit where the digits sat. */
private const val HEIGHT_SHARE = 1.15f

private const val SECONDS_SCALE = 0.45f
private const val SECONDS_GAP_COLUMNS = 1f
private const val SECONDS_ALPHA = 0.85f
private const val DATE_SCALE = 0.38f
private const val DATE_ALPHA = 0.85f
private const val RADIUS_FLOOR = 0.55f
private const val MILLIS_PER_SECOND = 1_000L
