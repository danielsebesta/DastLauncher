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

/**
 * A heading that starts a section: a letter in the app list, or a group in settings. TalkBack's heading
 * navigation moves from one to the next.
 *
 * @param contentDescription what TalkBack reads instead of [text], for example "Numbers and symbols" for "#".
 * @param contentPadding inset before the heading text; home zeroes it because the column already pads the
 *   headers to the rows' start margin.
 * @param minHeight the least height of the heading; settings pass [Sizes.SectionHeaderCompact] so a heading sits
 *   close to the card group it names. A heading is no touch target, so it needs no 48 dp.
 */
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
            .semantics {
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
                    // No inset of its own: the letter starts on the rows' icon axis (polish audit, 2026-12-15).
                    // Full-strength semibold on the wallpaper (maintainer polish): the variant tone read too faint
                    // while scanning the list fast. Surface headers below already take the primary role.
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
