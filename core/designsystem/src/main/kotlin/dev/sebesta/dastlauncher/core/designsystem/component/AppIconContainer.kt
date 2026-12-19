package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.shape.LocalAppIconShape
import dev.sebesta.dastlauncher.core.designsystem.shape.toShape
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes

private const val PLATED_ICON_SCALE = 0.72f

@Composable
fun AppIconContainer(
    modifier: Modifier = Modifier,
    shape: AppIconShape = LocalAppIconShape.current,
    clip: Boolean = true,
    plate: Boolean = false,
    size: Dp = Sizes.AppIcon,
    badge: (@Composable () -> Unit)? = null,
    icon: @Composable () -> Unit,
) {
    Box(modifier = modifier.size(size)) {
        val shapeOutline = shape.toShape()
        val clipped = Modifier.matchParentSize().then(if (clip) Modifier.clip(shapeOutline) else Modifier)
        val iconArea = if (plate) {
            clipped
                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                .padding(size * (1f - PLATED_ICON_SCALE) / 2)
        } else {
            clipped
        }
        Box(modifier = iconArea, contentAlignment = Alignment.Center) { icon() }
        if (badge != null) {
            Box(modifier = Modifier.align(Alignment.BottomEnd)) { badge() }
        }
    }
}
