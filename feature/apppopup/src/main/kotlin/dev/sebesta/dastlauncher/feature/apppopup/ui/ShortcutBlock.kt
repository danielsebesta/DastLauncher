package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntSize
import dev.sebesta.dastlauncher.core.designsystem.component.SegmentedCardGroup
import dev.sebesta.dastlauncher.core.designsystem.motion.AnimatedStateContent
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.PopupShortcut
import dev.sebesta.dastlauncher.feature.apppopup.R
import dev.sebesta.dastlauncher.feature.apppopup.ShortcutImage
import dev.sebesta.dastlauncher.feature.apppopup.logic.ShortcutSection
import dev.sebesta.dastlauncher.feature.apppopup.logic.shortcutLabel

private enum class ShortcutSectionKind {
    Hidden,
    NeedsHome,
    Listed,
}

private fun ShortcutSection.kind(): ShortcutSectionKind = when (this) {
    ShortcutSection.Hidden -> ShortcutSectionKind.Hidden
    ShortcutSection.NeedsHome -> ShortcutSectionKind.NeedsHome
    is ShortcutSection.Listed -> ShortcutSectionKind.Listed
}

@Composable
internal fun ShortcutBlock(
    section: ShortcutSection,
    onEvent: (AppPopupEvent) -> Unit,
    onCreateChoices: () -> Unit,
    modifier: Modifier = Modifier,
    grouped: Boolean = false,
    headingStyle: TextStyle? = null,
    loadIcon: (suspend (shortcutId: String, sizePx: Int) -> ShortcutImage?)? = null,
) {
    val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<IntSize>()
    AnimatedStateContent(
        state = section,
        key = { it.kind() },
        transitionSpec = {
            (fadeIn(effects) togetherWith fadeOut(effects)).using(SizeTransform(clip = false) { _, _ -> spatial })
        },
        modifier = modifier,
        label = "shortcut section",
    ) { _, current ->
        when (current) {
            ShortcutSection.Hidden -> Unit

            ShortcutSection.NeedsHome -> HomeRoleLine(
                onEvent = onEvent,
                grouped = grouped,
                headingStyle = headingStyle,
            )

            is ShortcutSection.Listed -> ListedShortcuts(
                section = current,
                onEvent = onEvent,
                onCreateChoices = onCreateChoices,
                grouped = grouped,
                headingStyle = headingStyle,
                loadIcon = loadIcon,
            )
        }
    }
}

@Composable
private fun HomeRoleLine(
    onEvent: (AppPopupEvent) -> Unit,
    modifier: Modifier = Modifier,
    grouped: Boolean = false,
    headingStyle: TextStyle? = null,
) {
    Column(modifier.fillMaxWidth()) {
        BlockHeading(text = stringResource(R.string.apppopup_heading_shortcuts), style = headingStyle)
        if (grouped) {
            SegmentedCardGroup(Modifier.padding(horizontal = Spacing.Large)) {
                item { HomeRoleCopy(onEvent, Modifier.padding(top = Spacing.Medium, bottom = Spacing.ExtraSmall)) }
            }
        } else {
            HomeRoleCopy(onEvent)
        }
    }
}

@Composable
private fun HomeRoleCopy(onEvent: (AppPopupEvent) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(
            text = stringResource(R.string.apppopup_shortcuts_need_home),
            modifier = Modifier.padding(horizontal = Spacing.Large),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        TextButton(
            onClick = { onEvent(AppPopupEvent.SetAsHome) },
            modifier = Modifier.padding(start = Spacing.ExtraSmall),
        ) {
            Text(text = stringResource(R.string.apppopup_set_as_home))
        }
    }
}

@Composable
private fun ListedShortcuts(
    section: ShortcutSection.Listed,
    onEvent: (AppPopupEvent) -> Unit,
    onCreateChoices: () -> Unit,
    modifier: Modifier = Modifier,
    grouped: Boolean = false,
    headingStyle: TextStyle? = null,
    loadIcon: (suspend (shortcutId: String, sizePx: Int) -> ShortcutImage?)? = null,
) {
    Column(modifier.fillMaxWidth()) {
        BlockHeading(text = stringResource(R.string.apppopup_heading_shortcuts), style = headingStyle)
        if (grouped) {
            SegmentedCardGroup(Modifier.padding(horizontal = Spacing.Large)) {
                section.shortcuts.forEach { shortcut ->
                    item { ShortcutRow(shortcut, canPin = section.canPin, onEvent = onEvent, loadIcon = loadIcon) }
                }
                if (section.creations.isNotEmpty()) {
                    item { CreateShortcutRow(section, onEvent, onCreateChoices) }
                }
            }
        } else {
            for (shortcut in section.shortcuts) {
                ShortcutRow(shortcut, canPin = section.canPin, onEvent = onEvent, loadIcon = loadIcon)
            }
            if (section.creations.isNotEmpty()) {
                CreateShortcutRow(section, onEvent, onCreateChoices)
            }
        }
    }
}

@Composable
private fun CreateShortcutRow(
    section: ShortcutSection.Listed,
    onEvent: (AppPopupEvent) -> Unit,
    onCreateChoices: () -> Unit,
) {
    PopupRow(
        label = stringResource(R.string.apppopup_create_shortcut),
        click = RowClick(onClick = { openCreation(section, onEvent, onCreateChoices) }),
        leading = { PopupRowIcon(imageVector = Icons.Outlined.Add, slot = Sizes.AppIcon) },
    )
}

private fun openCreation(
    section: ShortcutSection.Listed,
    onEvent: (AppPopupEvent) -> Unit,
    onCreateChoices: () -> Unit,
) {
    val only = section.creations.singleOrNull()
    if (only != null) onEvent(AppPopupEvent.CreateShortcut(only.id)) else onCreateChoices()
}

@Composable
private fun ShortcutRow(
    shortcut: PopupShortcut,
    canPin: Boolean,
    onEvent: (AppPopupEvent) -> Unit,
    modifier: Modifier = Modifier,
    loadIcon: (suspend (shortcutId: String, sizePx: Int) -> ShortcutImage?)? = null,
) {
    val style = MaterialTheme.typography.bodyLarge
    val measurer = rememberTextMeasurer()
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val textWidth = (constraints.maxWidth - reservedPx(canPin)).coerceAtLeast(0)
        val longFits = remember(shortcut.longLabel, textWidth) {
            shortcut.longLabel.isNotBlank() &&
                !measurer.measure(
                    text = shortcut.longLabel,
                    style = style,
                    maxLines = 1,
                    constraints = Constraints(maxWidth = textWidth),
                ).hasVisualOverflow
        }
        PopupRow(
            label = shortcutLabel(shortcut.shortLabel, shortcut.longLabel, longFits),
            click = RowClick(
                onClick = { onEvent(AppPopupEvent.LaunchShortcut(shortcut.id)) },
                onLongClick = if (canPin) {
                    { onEvent(AppPopupEvent.PinShortcut(shortcut.id, pinned = !shortcut.pinned)) }
                } else {
                    null
                },
                onLongClickLabel = if (canPin) {
                    stringResource(
                        if (shortcut.pinned) R.string.apppopup_remove_favourite else R.string.apppopup_add_favourite,
                    )
                } else {
                    null
                },
            ),
            leading = { ShortcutIcon(shortcutId = shortcut.id, label = shortcut.shortLabel, load = loadIcon) },
            trailing = {
                if (canPin) {
                    PinButton(pinned = shortcut.pinned, onClick = {
                        onEvent(AppPopupEvent.PinShortcut(shortcut.id, pinned = !shortcut.pinned))
                    })
                }
            },
        )
    }
}

@Composable
private fun reservedPx(canPin: Boolean): Int {
    val pin = if (canPin) Sizes.MinTouchTarget + Spacing.Medium else Spacing.ExtraSmall
    val width = Sizes.AppIcon + Spacing.Medium + pin + Spacing.Large + Spacing.Large
    return with(LocalDensity.current) { width.roundToPx() }
}

@Composable
private fun PinButton(
    pinned: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val description = stringResource(
        if (pinned) R.string.apppopup_remove_favourite else R.string.apppopup_add_favourite,
    )
    val icon = if (pinned) Icons.Filled.Star else Icons.Outlined.StarBorder
    if (pinned) {
        FilledIconButton(onClick = onClick, modifier = modifier) {
            Icon(imageVector = icon, contentDescription = description)
        }
    } else {
        IconButton(onClick = onClick, modifier = modifier) {
            Icon(
                imageVector = icon,
                contentDescription = description,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Preview
@Composable
private fun ShortcutBlockPreview() {
    DastLauncherTheme {
        ShortcutBlock(
            section = ShortcutSection.Listed(
                shortcuts = listOf(
                    PopupShortcut("go", "Navigate", "Navigate home", rank = 0, manifest = true),
                ),
                creations = emptyList(),
                canPin = true,
            ),
            onEvent = {},
            onCreateChoices = {},
        )
    }
}
