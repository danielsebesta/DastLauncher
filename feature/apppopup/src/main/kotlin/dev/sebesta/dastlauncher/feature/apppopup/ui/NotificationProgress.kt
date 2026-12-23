package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.apppopup.RowProgress
import kotlin.math.abs

private const val EDGE_TOLERANCE = 0.01f
private const val QUARTER = 0.25f
private const val HALF = 0.5f

@Composable
internal fun NotificationProgress(progress: RowProgress, modifier: Modifier = Modifier) {
    val fraction = progress.fraction
    when {
        fraction == null -> LinearProgressIndicator(modifier.fillMaxWidth())

        progress.segments.size > 1 || progress.points.isNotEmpty() ->
            SegmentedProgress(progress, fraction, modifier.fillMaxWidth())

        else -> LinearProgressIndicator(progress = { fraction }, modifier = modifier.fillMaxWidth())
    }
}

@Composable
private fun SegmentedProgress(progress: RowProgress, fraction: Float, modifier: Modifier = Modifier) {
    val done = MaterialTheme.colorScheme.primary
    val rest = MaterialTheme.colorScheme.secondaryContainer
    val doneMark = MaterialTheme.colorScheme.onPrimary
    Canvas(
        modifier
            .height(Spacing.Small)
            .semantics { progressBarRangeInfo = ProgressBarRangeInfo(fraction, 0f..1f) },
    ) {
        var start = 0f
        progress.segments.ifEmpty { listOf(1f) }.forEach { share ->
            drawPart(start, start + share, rest)
            if (fraction > start) drawPart(start, minOf(start + share, fraction), done)
            start += share
        }
        progress.pointsInsideSegments().forEach { point -> drawPoint(point, if (point <= fraction) doneMark else done) }
    }
}

internal fun RowProgress.pointsInsideSegments(): List<Float> {
    val edges = segments.runningReduce(Float::plus).dropLast(1)
    return points.filter { point -> edges.none { abs(it - point) < EDGE_TOLERANCE } }
}

private fun DrawScope.drawPart(from: Float, to: Float, color: Color) {
    val gap = Spacing.SegmentedGap.toPx()
    val left = from * size.width + if (from > 0f) gap / 2 else 0f
    val right = to * size.width - if (to < 1f) gap / 2 else 0f
    if (right <= left) return
    val x = if (layoutDirection == LayoutDirection.Rtl) size.width - right else left
    drawRoundRect(color, Offset(x, 0f), Size(right - left, size.height), CornerRadius(size.height / 2))
}

private fun DrawScope.drawPoint(at: Float, color: Color) {
    val radius = size.height / 4
    val x = (at * size.width).coerceIn(size.height / 2, size.width - size.height / 2)
    drawCircle(
        color,
        radius,
        Offset(if (layoutDirection == LayoutDirection.Rtl) size.width - x else x, size.height / 2),
    )
}

@Preview
@Composable
private fun NotificationProgressPreview() {
    DastLauncherTheme {
        NotificationProgress(
            RowProgress(fraction = 0.6f, segments = listOf(QUARTER, QUARTER, HALF), points = listOf(HALF + QUARTER)),
        )
    }
}
