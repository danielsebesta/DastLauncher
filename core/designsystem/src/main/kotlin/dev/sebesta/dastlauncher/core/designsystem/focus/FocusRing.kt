package dev.sebesta.dastlauncher.core.designsystem.focus

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme

/**
 * The tokens of the focus indicator every focusable shows for a keyboard, D-pad or gamepad: the Material 3 ring,
 * 3 dp thick and 2 dp clear of the control, with a 1 dp halo in the opposite tone on both sides. The halo is what
 * keeps the ring at 3:1 on any surface or wallpaper: one of the two tones always contrasts with what is behind.
 */
object FocusRing {
    val Width = 3.dp
    val HaloWidth = 1.dp
    val Offset = 2.dp

    /** The corner of the ring's own outline before it follows the control: soft, never a stadium on a wide row. */
    val Corner = 12.dp
}

/**
 * The two tones of a focus ring: [ring] is the one that carries the contrast, [halo] the opposite tone drawn on both
 * of its sides.
 */
@Immutable
class FocusRingColors(val ring: Color, val halo: Color) {
    override fun equals(other: Any?): Boolean = other is FocusRingColors && ring == other.ring && halo == other.halo

    override fun hashCode(): Int = 31 * ring.hashCode() + halo.hashCode()
}

/**
 * The ring tones for a control on a surface (the Material 3 `secondary` role over `surface`) or, with [onWallpaper],
 * for a control drawn straight on the wallpaper (the on-wallpaper text tone, which already clears 4.5:1 there, over
 * its opposite).
 */
@Composable
fun rememberFocusRingColors(onWallpaper: Boolean = false): FocusRingColors {
    val scheme = MaterialTheme.colorScheme
    val wallpaperText = DastTheme.onWallpaperColors.onWallpaper
    return remember(onWallpaper, scheme.secondary, scheme.surface, wallpaperText) {
        if (onWallpaper) {
            val halo = if (wallpaperText.luminance() > HALF) Color.Black else Color.White
            FocusRingColors(ring = wallpaperText, halo = halo)
        } else {
            FocusRingColors(ring = scheme.secondary, halo = scheme.surface)
        }
    }
}

/**
 * Draws the focus ring around a control that, or whose child, has keyboard, D-pad or gamepad focus, and only then: a
 * touch never shows it (the "focus-visible" rule). Put it first in the modifier of a Material 3 button, chip or icon
 * button, whose own click modifier takes no indication from the theme; a control that does (anything built on
 * `clickable` with the default indication) gets its ring from [FocusRingIndication] already.
 *
 * @param corner the corner radius of the control the ring follows; the ring grows by its gap and thickness.
 */
@Composable
fun Modifier.focusRing(
    colors: FocusRingColors = rememberFocusRingColors(),
    corner: Dp = FocusRing.Corner,
): Modifier {
    var focused by remember { mutableStateOf(false) }
    val inputMode = LocalInputModeManager.current
    return onFocusChanged { focused = it.hasFocus }.drawWithContent {
        drawContent()
        if (focused && inputMode.inputMode == InputMode.Keyboard) drawFocusRing(colors, corner)
    }
}

/** Draws the ring and its halo around the whole of this scope, outside its bounds. */
internal fun DrawScope.drawFocusRing(colors: FocusRingColors, corner: Dp) {
    val width = FocusRing.Width.toPx()
    val halo = FocusRing.HaloWidth.toPx()
    val grow = FocusRing.Offset.toPx() + width / 2f
    val topLeft = Offset(-grow, -grow)
    val ringSize = Size(size.width + 2f * grow, size.height + 2f * grow)
    val radius = CornerRadius(minOf(corner.toPx() + grow, minOf(ringSize.width, ringSize.height) / 2f))
    drawRoundRect(colors.halo, topLeft, ringSize, radius, Stroke(width + 2f * halo))
    drawRoundRect(colors.ring, topLeft, ringSize, radius, Stroke(width))
}

/**
 * Draws the ring and its halo inside the bounds of this scope, for a control whose parent clips what is drawn outside
 * it: a Material 3 surface clips to its shape before the click modifier draws its indication. A short control
 * (a button, an icon button) is a pill, so the ring follows half its height; a taller one keeps [FocusRing.Corner].
 */
internal fun DrawScope.drawFocusRingInside(colors: FocusRingColors) {
    val width = FocusRing.Width.toPx()
    val halo = FocusRing.HaloWidth.toPx()
    val shortest = minOf(size.width, size.height)
    val corner = if (shortest <= SHORT_CONTROL.toPx()) shortest / 2f else FocusRing.Corner.toPx()
    fun stroke(inset: Float, color: Color, strokeWidth: Float) {
        val radius = CornerRadius((corner - inset).coerceAtLeast(0f))
        drawRoundRect(
            color,
            Offset(inset, inset),
            Size(size.width - 2f * inset, size.height - 2f * inset),
            radius,
            Stroke(strokeWidth),
        )
    }
    stroke(halo / 2f, colors.halo, halo)
    stroke(halo + width / 2f, colors.ring, width)
    stroke(halo + width + halo / 2f, colors.halo, halo)
}

/** Controls up to this tall are pills (a 40 dp button, a 48 dp touch target): the ring follows half the height. */
private val SHORT_CONTROL = 48.dp

private const val HALF = 0.5f
