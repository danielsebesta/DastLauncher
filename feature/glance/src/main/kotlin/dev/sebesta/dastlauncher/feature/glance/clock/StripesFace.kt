package dev.sebesta.dastlauncher.feature.glance.clock

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.em
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme

@Composable
internal fun StripesFace(parts: ClockParts, ink: ClockInk, size: ClockSize, modifier: Modifier = Modifier) {
    ClockText(
        text = parts.hours + ":" + parts.minutes.orEmpty(),
        style = clockTextStyle(size, ClockStep.Large, ClockWeight.Heavy).copy(letterSpacing = STRIPE_TRACKING),
        ink = ink.withoutShadow(),
        modifier = modifier.cutIntoStripes(),
    )
}

private fun Modifier.cutIntoStripes(): Modifier = drawWithCache {
    val pitch = size.height / STRIPES
    val cut = pitch * CUT_SHARE
    val cuts = Path().apply {
        repeat(STRIPES + 1) { index ->
            val center = index * pitch + size.height * BASELINE_SHIFT
            addRect(Rect(-size.height, center - cut / 2f, size.width + size.height, center + cut / 2f))
        }
    }
    onDrawWithContent {
        clipPath(cuts, ClipOp.Difference) { this@onDrawWithContent.drawContent() }
    }
}

private const val STRIPES = 9
private const val CUT_SHARE = 0.26f
private const val BASELINE_SHIFT = 0.027f
private val STRIPE_TRACKING = 0.05.em

@Preview
@Composable
private fun StripesFacePreview() {
    DastLauncherTheme { StripesFace(ClockParts.of("14:30"), surfaceInk(), ClockSize.Header) }
}
