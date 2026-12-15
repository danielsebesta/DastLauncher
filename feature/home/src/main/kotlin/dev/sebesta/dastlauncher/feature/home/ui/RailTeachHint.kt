package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Durations
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.rail.RailLayout
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/** Down the rail and back, then down once more: enough to read as "slide along this" without lingering. */
private const val TEACH_SWEEPS = 3

/** How far up the pad's radius the finger capsule ends, so the pad circle covers the joint. */
private const val FINGER_PAD_OVERLAP = 0.4f

/**
 * The first-run rail coach mark (parity O4): a finger that slides the length of the rail a few times, drawn
 * from theme tokens like the rail's own glyphs. With reduced motion it is a static line of text instead.
 * It takes no touches — the home touch arbiter owns them; a rail touch or the end of the loops reports
 * [onFinish]. TalkBack hears the hint once, as a polite live region.
 */
@Composable
internal fun RailTeachHint(
    layout: RailLayout,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hint = stringResource(R.string.home_rail_teach_hint)
    Box(
        modifier
            .teachPlacement(layout)
            .semantics(mergeDescendants = true) {
                contentDescription = hint
                liveRegion = LiveRegionMode.Polite
            },
    ) {
        if (DastTheme.reducedMotion) {
            RailTeachStaticText(layout, onFinish)
        } else {
            RailTeachHand(layout, onFinish)
        }
    }
}

/**
 * The hint's box: the strip plus [HomeTokens.TeachHintRoom] kept inward of it, so the hand and the text
 * have room without ever covering the glyphs' column.
 */
@Composable
private fun Modifier.teachPlacement(layout: RailLayout): Modifier {
    val density = LocalDensity.current
    val room = with(density) { HomeTokens.TeachHintRoom.toPx() }
    val strip = layout.strip
    val (left, width) = if (layout.thumbSide == ThumbSide.Right) {
        (strip.left - room) to (room + strip.width)
    } else {
        strip.left to (strip.width + room)
    }
    return offset { IntOffset(left.roundToInt(), strip.top.roundToInt()) }
        .size(with(density) { width.toDp() }, with(density) { strip.height.toDp() })
}

@Composable
private fun RailTeachHand(layout: RailLayout, onFinish: () -> Unit) {
    val spatialSpec = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    val effectsSpec = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    val progress = remember { Animatable(0f) }
    val alpha = remember { Animatable(0f) }
    val currentOnFinish by rememberUpdatedState(onFinish)
    LaunchedEffect(Unit) {
        alpha.animateTo(1f, effectsSpec)
        repeat(TEACH_SWEEPS) { sweep ->
            progress.animateTo(if (sweep % 2 == 0) 1f else 0f, spatialSpec)
        }
        alpha.animateTo(0f, effectsSpec)
        currentOnFinish()
    }
    val density = LocalDensity.current
    val paint = TeachHandPaint(
        color = DastTheme.onWallpaperColors.onWallpaper,
        padRadius = with(density) { HomeTokens.TeachHandPadRadius.toPx() },
        fingerWidth = with(density) { HomeTokens.TeachFingerWidth.toPx() },
        fingerLength = with(density) { HomeTokens.TeachFingerLength.toPx() },
        glyphInset = with(density) { HomeTokens.GlyphEdgeInset.toPx() },
        shadowDy = with(density) { HomeTokens.GlyphShadowDy.toPx() },
        shadowAlpha = HomeTokens.GLYPH_SHADOW_ALPHA,
    )
    Canvas(Modifier.fillMaxSize()) {
        drawTeachHand(layout, progress.value, alpha.value, paint)
    }
}

/** The hand's metrics in pixels, read from [HomeTokens] like the rail glyphs' own paint. */
private class TeachHandPaint(
    val color: Color,
    val padRadius: Float,
    val fingerWidth: Float,
    val fingerLength: Float,
    val glyphInset: Float,
    val shadowDy: Float,
    val shadowAlpha: Float,
)

/**
 * A pointing finger: a pad at the tip and a capsule rising from it, in the rail glyphs' on-wallpaper
 * colour with the same soft offset shadow. [progress] runs 0 at the first entry's centre to 1 at the
 * last one's, so the tip travels exactly the column the letters occupy.
 */
private fun DrawScope.drawTeachHand(
    layout: RailLayout,
    progress: Float,
    alpha: Float,
    paint: TeachHandPaint,
) {
    val geometry = layout.geometry
    if (alpha <= 0f || geometry.count <= 0) return
    val top = geometry.centerY(0) - layout.strip.top
    val bottom = geometry.centerY(geometry.count - 1) - layout.strip.top
    val tipY = top + (bottom - top) * progress
    val centerX = if (layout.thumbSide == ThumbSide.Right) size.width - paint.glyphInset else paint.glyphInset
    val fingerTop = tipY - paint.padRadius - paint.fingerLength
    val fingerBottom = tipY - paint.padRadius * FINGER_PAD_OVERLAP
    fun DrawScope.drawFinger(tint: Color, amount: Float, dy: Float) {
        drawRoundRect(
            color = tint,
            topLeft = Offset(centerX - paint.fingerWidth / 2f, fingerTop + dy),
            size = Size(paint.fingerWidth, fingerBottom - fingerTop),
            cornerRadius = CornerRadius(paint.fingerWidth / 2f),
            alpha = amount,
        )
        drawCircle(tint, paint.padRadius, Offset(centerX, tipY + dy), alpha = amount)
    }
    drawFinger(Color.Black, alpha * paint.shadowAlpha, paint.shadowDy)
    drawFinger(paint.color, alpha, 0f)
}

/**
 * The reduced-motion form: one line of text just inward of the strip, centred on the rail's height. Nothing moves,
 * but it still goes by itself after [Durations.StaticHint], as the animated hand does after its sweeps, so the hint
 * is never left on home for good.
 */
@Composable
private fun BoxScope.RailTeachStaticText(layout: RailLayout, onFinish: () -> Unit) {
    val currentOnFinish by rememberUpdatedState(onFinish)
    LaunchedEffect(Unit) {
        delay(Durations.StaticHint)
        currentOnFinish()
    }
    val density = LocalDensity.current
    val stripWidth = with(density) { layout.strip.width.toDp() }
    val gap = Spacing.Small
    val right = layout.thumbSide == ThumbSide.Right
    Text(
        text = stringResource(R.string.home_rail_teach_hint),
        modifier = Modifier
            .align(if (right) Alignment.CenterEnd else Alignment.CenterStart)
            .padding(
                start = if (right) 0.dp else stripWidth + gap,
                end = if (right) stripWidth + gap else 0.dp,
            ),
        style = DastTheme.onWallpaperColors.shadowed(MaterialTheme.typography.labelLarge),
        color = DastTheme.onWallpaperColors.onWallpaper,
    )
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun RailTeachHintPreview() {
    DastLauncherTheme {
        val preview = rememberRailPreviewState()
        Box(Modifier.fillMaxSize()) {
            RailTeachHint(layout = preview.layout, onFinish = {})
        }
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun RailTeachHintLeftHandPreview() {
    DastLauncherTheme {
        val preview = rememberRailPreviewState(thumbSide = ThumbSide.Left)
        Box(Modifier.fillMaxSize()) {
            RailTeachHint(layout = preview.layout, onFinish = {})
        }
    }
}
