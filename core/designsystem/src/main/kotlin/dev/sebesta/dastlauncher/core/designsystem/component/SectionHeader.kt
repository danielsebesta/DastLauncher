package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

@Composable
fun SectionHeader(
    text: String,
    modifier: Modifier = Modifier,
    backdrop: Backdrop = Backdrop.Wallpaper,
    contentDescription: String? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = Spacing.Large),
    minHeight: Dp = Sizes.MinTouchTarget,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = minHeight)
            .padding(contentPadding)
            .semantics(mergeDescendants = true) {
                heading()
                if (contentDescription != null) this.contentDescription = contentDescription
            },
        contentAlignment = Alignment.CenterStart,
    ) {
        when (backdrop) {
            Backdrop.Wallpaper -> {
                val colors = DastTheme.onWallpaperColors
                Text(
                    text = text,
                    style = colors.shadowed(
                        MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    ),
                    color = colors.onWallpaper,
                )
            }

            Backdrop.Surface -> Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}
