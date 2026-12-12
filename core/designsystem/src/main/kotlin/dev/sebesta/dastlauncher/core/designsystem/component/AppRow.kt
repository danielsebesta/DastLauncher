package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Badge
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import dev.sebesta.dastlauncher.core.designsystem.R
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.onWallpaperScrim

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
 * @param customActions extra accessibility actions, so Switch Access users reach what gestures do.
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
    customActions: List<CustomAccessibilityAction> = emptyList(),
) {
    val states = listOfNotNull(profileLabel) + statusTags
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = Sizes.AppRowMinHeight)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
                onLongClickLabel = onLongClickLabel,
                role = Role.Button,
            )
            .semantics(mergeDescendants = true) {
                if (states.isNotEmpty()) stateDescription = states.joinToString(", ")
                if (customActions.isNotEmpty()) this.customActions = customActions
            }
            .padding(horizontal = Spacing.Large, vertical = Spacing.Small)
            .alpha(if (dimmed) DISABLED_CONTENT_ALPHA else 1f),
        horizontalArrangement = Arrangement.spacedBy(Spacing.Medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        icon()
        Column(
            modifier = Modifier
                .weight(1f)
                .onWallpaperScrim()
                .padding(horizontal = Spacing.ExtraSmall),
        ) {
            AppRowTitle(label = label, statusTags = statusTags)
            preview?.invoke()
        }
        if (notificationCount > 0) NotificationCountBadge(count = notificationCount)
    }
}

@Composable
private fun AppRowTitle(label: String, statusTags: List<String>) {
    CompositionLocalProvider(LocalContentColor provides DastTheme.onWallpaperColors.onWallpaper) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(Spacing.Small),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            statusTags.forEach { tag ->
                StatusTag(text = tag, modifier = Modifier.clearAndSetSemantics { })
            }
        }
    }
}

@Composable
private fun NotificationCountBadge(count: Int) {
    val description = pluralStringResource(R.plurals.designsystem_notification_count, count, count)
    Badge(modifier = Modifier.clearAndSetSemantics { contentDescription = description }) {
        Text(text = count.toString())
    }
}
