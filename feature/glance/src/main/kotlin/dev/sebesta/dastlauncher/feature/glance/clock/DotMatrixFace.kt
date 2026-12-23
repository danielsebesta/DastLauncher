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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import dev.sebesta.dastlauncher.core.designsystem.motion.ExpressiveMotion
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.feature.glance.DotMatrixClockOptions
import kotlinx.coroutines.delay
import java.util.Calendar
import kotlin.math.min

@Composable
internal fun DotMatrixFace(
    parts: ClockParts,
    ink: ClockInk,
    size: ClockSize,
    options: DotMatrixClockOptions,
    modifier: Modifier = Modifier,
    secondOverride: Int? = null,
) {
    val shown = options.normalized()
    val text = parts.hours + ":" + parts.minutes.orEmpty()
    ExpressiveMotion {
        DotMatrixCanvas(
            text = text,
            ink = ink,
            clockSize = size,
            options = shown,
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
    modifier: Modifier = Modifier,
    secondOverride: Int? = null,
) {
    val reducedMotion = DastTheme.reducedMotion
    val effectsSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val fastEffectsSpec = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    val main = rememberAnimatedPattern(text, reducedMotion, effectsSpec)
    val seconds = rememberAnimatedSeconds(options.showSeconds, reducedMotion, fastEffectsSpec, secondOverride)
    val preferredCellPx = dotCellPx(clockSize)
    val mainColumns = DotMatrixGlyphs.columnsOf(text)
    val secondsColumns = if (options.showSeconds) {
        DotMatrixGlyphs.columnsOf(secondsText(0)) * SECONDS_SCALE + SECONDS_GAP_COLUMNS
    } else {
        0f
    }
    val columns = mainColumns + secondsColumns
    Canvas(modifier.dotGrid(columns, preferredCellPx)) {
        val cellPx = min(preferredCellPx, size.width / columns)
        drawDotMatrix(main, seconds, mainColumns, cellPx, ink, options)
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
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(showSeconds, reducedMotion, secondOverride, lifecycle) {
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
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            seconds.intValue = currentSecond()
            leaving = null
            progress.snapTo(1f)
            while (true) {
                delay(millisToNextSecond())
                val next = currentSecond()
                if (next == seconds.intValue) continue
                if (reducedMotion) {
                    seconds.intValue = next
                } else {
                    leaving = DotMatrixGlyphs.patternOf(secondsText(seconds.intValue))
                    seconds.intValue = next
                    if (progress.value >= 1f) progress.snapTo(0f)
                    progress.animateTo(1f, effectsSpec)
                    leaving = null
                }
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

private fun secondsText(second: Int): String = ":" + second.toString().padStart(2, '0')

private fun currentSecond(): Int = Calendar.getInstance().get(Calendar.SECOND)

private fun millisToNextSecond(): Long = MILLIS_PER_SECOND - (System.currentTimeMillis() % MILLIS_PER_SECOND) + 1

private const val SECONDS_SCALE = 0.45f
private const val SECONDS_GAP_COLUMNS = 1f
private const val SECONDS_ALPHA = 0.85f
private const val MILLIS_PER_SECOND = 1_000L
