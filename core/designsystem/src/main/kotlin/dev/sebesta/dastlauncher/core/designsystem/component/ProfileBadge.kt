package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes

/**
 * The small badge on an app icon that marks a work, clone or private app. Decorative: the row speaks the
 * profile's name instead.
 *
 * @param painter the system's badge for the profile, or `designsystem_ic_work` when it cannot be loaded.
 * @param tint [Color.Unspecified] keeps the system badge's own colours.
 */
@Composable
fun ProfileBadge(
    painter: Painter,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    Box(
        modifier = modifier
            .size(Sizes.ProfileBadge)
            .background(MaterialTheme.colorScheme.surfaceContainerHighest, CircleShape)
            .padding(Sizes.ProfileBadgePadding),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painter = painter, contentDescription = null, tint = tint)
    }
}
