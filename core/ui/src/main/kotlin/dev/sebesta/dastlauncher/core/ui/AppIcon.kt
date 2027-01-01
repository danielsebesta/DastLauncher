package dev.sebesta.dastlauncher.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import dev.sebesta.dastlauncher.core.designsystem.component.AppIconContainer
import dev.sebesta.dastlauncher.core.designsystem.component.SUSPENDED_ICON_ALPHA
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.shape.LocalAppIconShape
import dev.sebesta.dastlauncher.core.designsystem.shape.toShape
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.GreyscaleFilter
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.greyInMonochrome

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
    maskable: Boolean = false,
    showLetter: Boolean = false,
    icon: (@Composable () -> Unit)? = null,
) {
    val effectiveModifier = when {
        desaturated -> modifier.suspendedIcon()
        themed -> modifier
        else -> modifier.greyInMonochrome()
    }
    val platformCuts = shape == AppIconShape.System
    AppIconContainer(
        shape = shape,
        modifier = effectiveModifier,
        clip = icon == null || !platformCuts || themed || maskable,
        plate = !platformCuts && legacy && !themed && !maskable,
        size = size,
        badge = badge,
    ) {
        if (themed && icon != null) {
            ThemedGlyph(shape, icon)
        } else {
            icon?.invoke()
        }
        if (showLetter) LetterIcon(label, shape, size)
    }
}

@Composable
private fun ThemedGlyph(shape: AppIconShape, icon: @Composable () -> Unit) {
    val bare = DastTheme.monochrome
    val plateColour = if (bare) Color.Transparent else MaterialTheme.colorScheme.secondaryContainer
    val glyphTint = if (bare) LocalContentColor.current else MaterialTheme.colorScheme.onSecondaryContainer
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
                .graphicsLayer { colorFilter = ColorFilter.tint(glyphTint) },
        ) {
            icon()
        }
    }
}

private fun Modifier.suspendedIcon(): Modifier = graphicsLayer {
    alpha = SUSPENDED_ICON_ALPHA
    colorFilter = GreyscaleFilter
}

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
            text = label.take(1).uppercase(LocalLocale.current.platformLocale),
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
