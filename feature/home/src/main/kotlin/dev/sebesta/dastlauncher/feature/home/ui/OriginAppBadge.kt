package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import dev.sebesta.dastlauncher.core.designsystem.shape.LocalAppIconShape
import dev.sebesta.dastlauncher.core.designsystem.shape.toShape
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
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
) {
    Box(
        modifier = modifier
            .clearAndSetSemantics {}
            .background(MaterialTheme.colorScheme.surfaceContainerHighest, LocalAppIconShape.current.toShape())
            .padding(HomeTokens.OriginBadgeRing),
    ) {
        AppIcon(id = id, label = label, size = iconSize * HomeTokens.ORIGIN_BADGE_SHARE)
    }
}

@Preview
@Composable
private fun OriginAppBadgePreview() {
    val app = PreviewData.favourites.first()
    DastLauncherTheme { OriginAppBadge(id = app.id, label = app.label, iconSize = Sizes.AppIcon) }
}
