package dev.sebesta.dastlauncher.core.designsystem.wallpaper

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import dev.sebesta.dastlauncher.core.designsystem.shape.roundedCornerShape
import dev.sebesta.dastlauncher.core.designsystem.theme.CornerRadius
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme

/**
 * The rounded plate a row drawn straight on the wallpaper wears only while it is in use: pressed, hovered or
 * focused, and through a swipe, which keeps the pointer down. At rest it draws nothing at all, so home reads as
 * text on the wallpaper lifted by [OnWallpaperColors.shadow] rather than a column of dark cards
 * (maintainer, 2026-12-15).
 *
 * The plate fades in over the theme's default effects spec, which the theme swaps for a snap while reduced motion
 * is on, so it appears at once then and never eases: no motion is added by the highlight itself.
 *
 * [interactionSource] must be the one the row's click modifier collects into, so the two never disagree about
 * whether the row is down.
 */
@Composable
fun Modifier.wallpaperRowContainer(
    interactionSource: InteractionSource,
    shape: Shape = roundedCornerShape(CornerRadius.SegmentedOuter),
): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val hovered by interactionSource.collectIsHoveredAsState()
    val focused by interactionSource.collectIsFocusedAsState()
    val alpha by animateFloatAsState(
        targetValue = if (pressed || hovered || focused) 1f else 0f,
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "wallpaperRowContainer",
    )
    // Over the solid list scrim the rows read the surface roles, which carry no on-wallpaper tone: the plate is then
    // the tonal highlight the scrubbed row already uses, so a list row still answers a press.
    val onWallpaper = DastTheme.onWallpaperColors.container
    val container = if (onWallpaper.alpha > 0f) onWallpaper else MaterialTheme.colorScheme.secondaryContainer
    if (alpha <= 0f) return this
    return background(container.copy(alpha = container.alpha * alpha), shape)
}
