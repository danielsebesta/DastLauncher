package dev.sebesta.dastlauncher.core.ui.launch

import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.platform.LocalGraphicsContext

@Composable
fun currentLaunchIcons(): LaunchIcons? = (LocalActivity.current as? LaunchIconOwner)?.launchIcons

@Composable
fun Modifier.launchIcon(target: Any, place: IconPlace, isPrivate: Boolean = false): Modifier {
    val icons = currentLaunchIcons() ?: return this
    val graphics = LocalGraphicsContext.current
    val isLandingSpot = place.isLandingSpot && !isPrivate
    val icon = remember(icons, target, isLandingSpot, graphics) { PlacedIcon(target, isLandingSpot, graphics) }
    DisposableEffect(icons, icon) {
        icons.add(icon)
        onDispose { icons.remove(icon) }
    }
    return onPlaced { icon.coordinates = it }.drawWithContent { with(icon) { drawIcon() } }.graphicsLayer {
        val scale = icons.echo.scaleOf(target)
        scaleX = scale
        scaleY = scale
    }
}
