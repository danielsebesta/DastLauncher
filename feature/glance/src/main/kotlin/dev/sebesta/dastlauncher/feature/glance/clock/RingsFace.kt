package dev.sebesta.dastlauncher.feature.glance.clock

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.motion.ExpressiveMotion
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

@Composable
internal fun RingsFace(parts: ClockParts, ink: ClockInk, size: ClockSize, modifier: Modifier = Modifier) {
    val minutes = (parts.minuteValue ?: 0) / MINUTES_IN_HOUR
    val hours = ((parts.hourValue ?: 0) % HOURS_ON_DIAL + minutes) / HOURS_ON_DIAL
    ExpressiveMotion {
        Row(modifier, horizontalArrangement = Arrangement.spacedBy(Spacing.Small)) {
            Ring(parts.hours, hours, ink, size)
            Ring(parts.minutes.orEmpty(), minutes, ink, size)
        }
    }
}

@Composable
private fun RowScope.Ring(number: String, elapsed: Float, ink: ClockInk, size: ClockSize) {
    val style = clockTextStyle(size, ClockStep.Compact, ClockWeight.Semibold)
    val diameter = with(LocalDensity.current) { (style.fontSize * DIAMETER_SHARE).toDp() }
    val shown by animateFloatAsState(
        targetValue = elapsed,
        animationSpec = if (DastTheme.reducedMotion) snap() else MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "clock ring",
    )
    val measurer = rememberTextMeasurer()
    Canvas(Modifier.weight(1f, fill = false).widthIn(max = diameter).aspectRatio(1f)) {
        drawRing(shown, ink)
        val fitting = ink.style(style.copy(fontSize = (this.size.width / DIAMETER_SHARE).toSp()))
        val digits = measurer.measure(number, fitting, softWrap = false, maxLines = 1)
        drawText(
            textLayoutResult = digits,
            color = ink.primary,
            topLeft = Offset(center.x - digits.size.width / 2f, center.y - digits.size.height / 2f),
        )
    }
}

private fun DrawScope.drawRing(elapsed: Float, ink: ClockInk) {
    val stroke = Stroke(width = size.minDimension * STROKE_SHARE, cap = StrokeCap.Round)
    val inset = stroke.width / 2f
    val arc = Size(size.width - stroke.width, size.height - stroke.width)
    drawCircle(ink.primary, radius = arc.minDimension / 2f, alpha = TRACK_ALPHA, style = stroke)
    if (elapsed > 0f) {
        drawArc(
            color = ink.primary,
            startAngle = TWELVE_O_CLOCK,
            sweepAngle = elapsed.coerceAtMost(1f) * FULL_TURN,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arc,
            style = stroke,
        )
    }
}

private const val MINUTES_IN_HOUR = 60f
private const val HOURS_ON_DIAL = 12
private const val DIAMETER_SHARE = 2.4f
private const val STROKE_SHARE = 0.075f
private const val TRACK_ALPHA = 0.2f
private const val TWELVE_O_CLOCK = -90f
private const val FULL_TURN = 360f

@Preview
@Composable
private fun RingsFacePreview() {
    DastLauncherTheme { RingsFace(ClockParts.of("14:30"), surfaceInk(), ClockSize.Header) }
}
