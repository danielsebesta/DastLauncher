package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.platform.LocalDensity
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
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.dipsWhenTouched
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.rememberRowTouch
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.wallpaperRowContainer

@Composable
fun AppRow(
    label: String,
    onClick: (() -> Unit)?,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    onLongClickLabel: String? = null,
    preview: (@Composable () -> Unit)? = null,
    notificationCount: Int = 0,
    profileLabel: String? = null,
    statusTags: List<String> = emptyList(),
    spokenStates: List<String> = emptyList(),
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
    val states = listOfNotNull(profileLabel) + spokenStates + statusTags
    val interactionSource = remember { MutableInteractionSource() }
    val touch = rememberRowTouch()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = minHeight)
            .rowPress(
                backdrop = backdrop,
                shape = MaterialTheme.shapes.extraLarge,
                interactionSource = interactionSource,
                click = RowClickActions(onClick, onClickLabel, onLongClick, onLongClickLabel),
            )
            .then(
                if (backdrop == Backdrop.Wallpaper) {
                    Modifier.wallpaperRowContainer(interactionSource, active, touch = touch)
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
        CompositionLocalProvider(LocalContentColor provides rowContentColor(backdrop, suspended)) {
            Box(Modifier.dipsWhenTouched(touch)) { icon() }
        }
        if (showLabel) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = Spacing.ExtraSmall),
            ) {
                AppRowTitle(label, statusTags, backdrop, suspended, notificationCount, notificationCountExceedsCap)
                preview?.invoke()
            }
        }
        if (!showLabel) AppRowCount(notificationCount, notificationCountExceedsCap, backdrop)
        trailing?.invoke()
    }
}

@Composable
private fun AppRowCount(count: Int, exceedsCap: Boolean, backdrop: Backdrop) {
    if (count > 0) {
        if (backdrop == Backdrop.Wallpaper) {
            val accents = DastTheme.onWallpaperColors.accents
            NotificationCountBadge(
                count = count,
                exceedsCap = exceedsCap,
                containerColor = accents.onContainer.takeOrElse { MaterialTheme.colorScheme.primary },
                contentColor = accents.container.takeOrElse { MaterialTheme.colorScheme.onPrimary },
            )
        } else {
            NotificationCountBadge(count = count, exceedsCap = exceedsCap)
        }
    }
}

@Composable
private fun AppRowTitle(
    label: String,
    statusTags: List<String>,
    backdrop: Backdrop,
    suspended: Boolean,
    count: Int,
    exceedsCap: Boolean,
) {
    val colors = DastTheme.onWallpaperColors
    val color = rowContentColor(backdrop, suspended)
    val title = MaterialTheme.typography.titleMedium
    val style = if (backdrop == Backdrop.Wallpaper) colors.shadowed(title) else title
    CompositionLocalProvider(LocalContentColor provides color) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(Spacing.Small),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = style,
                maxLines = if (backdrop == Backdrop.Wallpaper && LocalDensity.current.fontScale >= LARGE_LABEL_SCALE) {
                    Int.MAX_VALUE
                } else {
                    2
                },
                overflow = TextOverflow.Ellipsis,
            )
            AppRowCount(count, exceedsCap, backdrop)
            statusTags.forEach { tag ->
                StatusTag(text = tag, modifier = Modifier.clearAndSetSemantics { })
            }
        }
    }
}

@Composable
@ReadOnlyComposable
private fun rowContentColor(backdrop: Backdrop, suspended: Boolean): Color {
    val colors = DastTheme.onWallpaperColors
    val scheme = MaterialTheme.colorScheme
    return when (backdrop) {
        Backdrop.Wallpaper -> if (suspended) colors.onWallpaperVariant else colors.onWallpaper
        Backdrop.Surface -> if (suspended) scheme.onSurfaceVariant else scheme.onSurface
    }
}

private const val LARGE_LABEL_SCALE = 1.5f

private class RowClickActions(
    val onClick: (() -> Unit)?,
    val onClickLabel: String?,
    val onLongClick: (() -> Unit)?,
    val onLongClickLabel: String?,
)

private fun Modifier.rowPress(
    backdrop: Backdrop,
    shape: Shape,
    interactionSource: MutableInteractionSource,
    click: RowClickActions,
): Modifier {
    if (click.onClick == null) return this
    val onSurface = backdrop == Backdrop.Surface
    return then(if (onSurface) Modifier.clip(shape) else Modifier)
        .combinedClickable(
            interactionSource = interactionSource,
            indication = if (onSurface) ripple() else null,
            onClick = click.onClick,
            onClickLabel = click.onClickLabel,
            onLongClick = click.onLongClick,
            onLongClickLabel = click.onLongClickLabel,
            role = Role.Button,
        )
}
