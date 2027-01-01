package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import dev.sebesta.dastlauncher.core.designsystem.shape.LocalAppIconShape
import dev.sebesta.dastlauncher.core.designsystem.shape.toShape
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.icons.AppIcon
import dev.sebesta.dastlauncher.feature.home.data.PreviewData

@Composable
internal fun OriginAppBadge(
    id: AppEntryId,
    label: String,
    iconSize: Dp,
    modifier: Modifier = Modifier,
    dimmed: Boolean = false,
) {
    val ring = if (DastTheme.monochrome) Color.Transparent else MaterialTheme.colorScheme.surfaceContainerHighest
    Box(
        modifier = modifier
            .clearAndSetSemantics {}
            .background(ring, LocalAppIconShape.current.toShape())
            .padding(HomeTokens.OriginBadgeRing),
    ) {
        AppIcon(id = id, label = label, size = iconSize * HomeTokens.ORIGIN_BADGE_SHARE, desaturated = dimmed)
    }
}

@Composable
internal fun Modifier.leavesRoomForOrigin(iconSize: Dp): Modifier {
    val shape = LocalAppIconShape.current.toShape()
    return drawWithCache {
        val badge = (iconSize * HomeTokens.ORIGIN_BADGE_SHARE + HomeTokens.OriginBadgeRing * 2).toPx()
        val outline = shape.createOutline(Size(badge, badge), layoutDirection, this)
        val left = if (layoutDirection == LayoutDirection.Ltr) size.width - badge else 0f
        val room = Path().apply {
            addOutline(outline)
            translate(Offset(left, size.height - badge))
        }
        onDrawWithContent { clipPath(room, ClipOp.Difference) { this@onDrawWithContent.drawContent() } }
    }
}

@Preview
@Composable
private fun OriginAppBadgePreview() {
    val app = PreviewData.favourites.first()
    DastLauncherTheme { OriginAppBadge(id = app.id, label = app.label, iconSize = Sizes.AppIcon) }
}
