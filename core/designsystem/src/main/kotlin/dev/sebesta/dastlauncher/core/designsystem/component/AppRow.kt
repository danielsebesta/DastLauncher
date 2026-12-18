package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.wallpaperRowContainer

/**
 * One app on the wallpaper: icon, name and, optionally, its newest notification and a notification count.
 * Used for favourites and for the app list.
 *
 * TalkBack reads the name followed by the states, for example "Gmail, work, paused".
 *
 * @param icon usually an [AppIconContainer].
 * @param preview usually a [NotificationPreviewLine].
 * @param profileLabel spoken after the name for apps outside the personal profile ("Work"); the icon carries
 *   the visual badge.
 * @param statusTags short states shown as text tags and spoken after the profile ("Paused", "New").
 * @param dimmed draws the row at the disabled opacity while it stays clickable, as for paused work apps.
 * @param suspended draws the label in the secondary (variant) colour, as for an app the system has paused; the
 *   caller greys the icon out with `AppIcon(desaturated = true)`, and the row is not dimmed as a whole.
 * @param backdrop what the row is drawn on: the wallpaper on home, or a surface such as the search screen.
 * @param trailing a mark at the end of the row, such as the best-match key in search; read with the row.
 * @param customActions extra accessibility actions, so Switch Access users reach what gestures do.
 * @param onClickLabel what TalkBack reads for the tap action, for example "Open"; null reads the generic action.
 * @param showLabel false draws the icon (and badge and trailing) with no name column, for icon-only favourite
 *   rows; [label] is still the row's accessible name.
 * @param notificationCountExceedsCap true when [notificationCount] was capped, so the badge reads and shows as
 *   over the cap ("99+").
 * @param minHeight the row's minimum height; by default the [dev.sebesta.dastlauncher.core.designsystem.theme.ListDensity]
 *   preset's pitch.
 * @param contentPadding inset inside the row's click and highlight area: the plate a wallpaper row wears while in
 *   use reaches this far past the icon and the label.
 * @param active shows that plate for a use the row's own click does not see, such as a drag, a swipe or a rail
 *   choose; a press, hover or focus shows it anyway.
 */
@Composable
fun AppRow(
    label: String,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    onLongClickLabel: String? = null,
    preview: (@Composable () -> Unit)? = null,
    notificationCount: Int = 0,
    profileLabel: String? = null,
    statusTags: List<String> = emptyList(),
    dimmed: Boolean = false,
    suspended: Boolean = false,
    backdrop: Backdrop = Backdrop.Wallpaper,
    trailing: (@Composable () -> Unit)? = null,
    customActions: List<CustomAccessibilityAction> = emptyList(),
    onClickLabel: String? = null,
    showLabel: Boolean = true,
    notificationCountExceedsCap: Boolean = false,
    minHeight: Dp = DastTheme.listDensity.rowMinHeight,
    contentPadding: PaddingValues = PaddingValues(horizontal = Spacing.Large, vertical = Spacing.Small),
    active: Boolean = false,
) {
    val states = listOfNotNull(profileLabel) + statusTags
    val interactionSource = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = minHeight)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                onClickLabel = onClickLabel,
                onLongClick = onLongClick,
                onLongClickLabel = onLongClickLabel,
                role = Role.Button,
            )
            .then(
                if (backdrop == Backdrop.Wallpaper) {
                    Modifier.wallpaperRowContainer(interactionSource, active)
                } else {
                    Modifier
                },
            )
            .semantics(mergeDescendants = true) {
                if (!showLabel) contentDescription = label
                if (states.isNotEmpty()) stateDescription = states.joinToString(", ")
                if (customActions.isNotEmpty()) this.customActions = customActions
            }
            .padding(contentPadding)
            .then(if (dimmed) Modifier.alpha(DISABLED_CONTENT_ALPHA) else Modifier),
        horizontalArrangement = Arrangement.spacedBy(Spacing.Medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        icon()
        if (showLabel) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = Spacing.ExtraSmall),
            ) {
                AppRowTitle(label = label, statusTags = statusTags, backdrop = backdrop, suspended = suspended)
                preview?.invoke()
            }
        }
        if (notificationCount > 0) {
            if (backdrop == Backdrop.Wallpaper) {
                // The wallpaper's own accent pill, the one the Dast Button wears, so the count sits with the home.
                val accents = DastTheme.onWallpaperColors.accents
                NotificationCountBadge(
                    count = notificationCount,
                    exceedsCap = notificationCountExceedsCap,
                    containerColor = accents.container.takeOrElse { MaterialTheme.colorScheme.secondaryContainer },
                    contentColor = accents.onContainer.takeOrElse { MaterialTheme.colorScheme.onSecondaryContainer },
                )
            } else {
                NotificationCountBadge(count = notificationCount, exceedsCap = notificationCountExceedsCap)
            }
        }
        trailing?.invoke()
    }
}

@Composable
private fun AppRowTitle(label: String, statusTags: List<String>, backdrop: Backdrop, suspended: Boolean) {
    val colors = DastTheme.onWallpaperColors
    val scheme = MaterialTheme.colorScheme
    val color = when (backdrop) {
        Backdrop.Wallpaper -> if (suspended) colors.onWallpaperVariant else colors.onWallpaper
        Backdrop.Surface -> if (suspended) scheme.onSurfaceVariant else scheme.onSurface
    }
    val title = MaterialTheme.typography.titleMedium
    // The row draws no container at rest, so the shadow is what lifts the name off a busy wallpaper.
    val style = if (backdrop == Backdrop.Wallpaper) colors.shadowed(title) else title
    CompositionLocalProvider(LocalContentColor provides color) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(Spacing.Small),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = style,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            statusTags.forEach { tag ->
                StatusTag(text = tag, modifier = Modifier.clearAndSetSemantics { })
            }
        }
    }
}
