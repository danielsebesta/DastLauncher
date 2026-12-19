package dev.sebesta.dastlauncher.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import dev.sebesta.dastlauncher.core.designsystem.component.AppIconContainer
import dev.sebesta.dastlauncher.core.designsystem.component.SUSPENDED_ICON_ALPHA
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.shape.LocalAppIconShape
import dev.sebesta.dastlauncher.core.designsystem.shape.toShape
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes

/**
 * The icon of one app, in [shape]: the shape the user chose, unless a caller says otherwise. It draws only what the
 * caller resolved: [icon] fills the container, and the first letter of [label] is drawn over it when [showLetter]
 * says the app has no icon to give (it was removed, or its profile is locked). Neither given, the container stays
 * empty while the icon is being asked for. Who loads the icon is the caller's business; `data/icons` ships a loading
 * `AppIcon` with this one's old signature.
 *
 * With [AppIconShape.System] the platform cuts an adaptive icon with the device's own mask and a legacy icon is drawn
 * as the app made it, scaled to fit, with no plate and no cut. With any other shape the design system cuts the icon,
 * and a legacy icon ([legacy]), which has no layers to fill the shape, sits on a plate. Decorative: the row that
 * shows it carries the name.
 *
 * @param badge drawn over the bottom end corner, typically a profile badge.
 * @param desaturated draws the icon in greyscale at the suspended opacity, as for an app the system has paused
 *   (home design brief, section 11); the letter shown without an icon is treated the same way.
 * @param legacy whether the drawn icon is a single-layer picture, which sits on a plate in a chosen shape.
 * @param themed whether [icon] is a monochrome glyph: it is tinted in `onSecondaryContainer` on a
 *   `secondaryContainer` plate (customisation spec rule 21), in every shape: the calmest accent container, so a
 *   column of themed icons reads as a quiet tint of the wallpaper rather than a row of filled buttons.
 * @param showLetter draws the first letter of [label] over [icon], for an app with no icon to give.
 * @param icon the already-resolved icon picture, or null while it is not (yet) there.
 */
@Composable
fun AppIcon(
    label: String,
    modifier: Modifier = Modifier,
    shape: AppIconShape = LocalAppIconShape.current,
    size: Dp = Sizes.AppIcon,
    badge: (@Composable () -> Unit)? = null,
    desaturated: Boolean = false,
    legacy: Boolean = false,
    themed: Boolean = false,
    showLetter: Boolean = false,
    icon: (@Composable () -> Unit)? = null,
) {
    val effectiveModifier = if (desaturated) modifier.suspendedIcon() else modifier
    val platformCuts = shape == AppIconShape.System
    AppIconContainer(
        shape = shape,
        modifier = effectiveModifier,
        // Without an icon the letter is the whole content, clipped by the container as the old no-loader path did.
        clip = icon == null || !platformCuts || themed,
        plate = !platformCuts && legacy && !themed,
        size = size,
        badge = badge,
    ) {
        if (themed && icon != null) {
            ThemedGlyph(shape, size, icon)
        } else {
            icon?.invoke()
        }
        if (showLetter) LetterIcon(label, shape, size)
    }
}

// The same margin a plated legacy icon keeps inside its plate, so a glyph and a legacy icon read at one size.
private const val GLYPH_INSET_FRACTION = 0.14f

/** A monochrome glyph on its plate: the plate fills [shape], the glyph is shrunk inside it and tinted to sit on it. */
@Composable
private fun ThemedGlyph(shape: AppIconShape, size: Dp, icon: @Composable () -> Unit) {
    val plateColour = MaterialTheme.colorScheme.secondaryContainer
    val glyphTint = MaterialTheme.colorScheme.onSecondaryContainer
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(shape.toShape())
            .background(plateColour),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(size * GLYPH_INSET_FRACTION)
                .graphicsLayer { colorFilter = ColorFilter.tint(glyphTint) },
        ) {
            icon()
        }
    }
}

/** Greyscale (saturation 0) at [SUSPENDED_ICON_ALPHA]: how a suspended app's icon is drawn. */
private fun Modifier.suspendedIcon(): Modifier = graphicsLayer {
    alpha = SUSPENDED_ICON_ALPHA
    colorFilter = ColorFilter.colorMatrix(GREYSCALE_MATRIX)
}

private val GREYSCALE_MATRIX = ColorMatrix(
    floatArrayOf(
        0.213f, 0.715f, 0.072f, 0f, 0f,
        0.213f, 0.715f, 0.072f, 0f, 0f,
        0.213f, 0.715f, 0.072f, 0f, 0f,
        0f, 0f, 0f, 1f, 0f,
    ),
)

@Composable
private fun LetterIcon(label: String, shape: AppIconShape, size: Dp) {
    val typography = MaterialTheme.typography.titleMedium
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(shape.toShape())
            .background(MaterialTheme.colorScheme.secondaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label.take(1).uppercase(),
            style = typography.copy(fontSize = typography.fontSize * (size / Sizes.AppIcon)),
            color = MaterialTheme.colorScheme.onSecondaryContainer,
        )
    }
}

@Preview
@Composable
private fun AppIconLetterPreview() {
    DastLauncherTheme { AppIcon(label = "Maps", shape = AppIconShape.Circle, showLetter = true) }
}
