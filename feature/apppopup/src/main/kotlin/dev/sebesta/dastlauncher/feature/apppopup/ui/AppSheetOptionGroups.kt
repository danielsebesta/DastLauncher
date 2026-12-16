package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ViewList
import androidx.compose.material.icons.outlined.NotInterested
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.SegmentedCardGroup
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsNavigationRow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.AppSheetContent
import dev.sebesta.dastlauncher.feature.apppopup.R
import dev.sebesta.dastlauncher.feature.apppopup.ScreenTimeInfo
import dev.sebesta.dastlauncher.feature.apppopup.logic.SheetAction
import dev.sebesta.dastlauncher.feature.apppopup.logic.showsAppSwitches
import dev.sebesta.dastlauncher.feature.apppopup.logic.useActionList

/**
 * The rows below the Actions tiles, each group a [SegmentedCardGroup] so none sits flat on the sheet: Add widget,
 * Change icon, Screen time and Popup content; then the per-app switches; then "Don't suggest" for a suggested app.
 * Every row is one list item with the same 24 dp outlined icon in `onSurfaceVariant`, so the texts share one
 * vertical line; the rows that open another page (Change icon, Popup content) end in a chevron. Groups a given
 * entry does not have are left out, with their gap.
 */
@Composable
internal fun AppSheetOptionGroups(
    content: AppSheetContent,
    offered: List<SheetAction>,
    ownPackageName: String,
    onEvent: (AppPopupEvent) -> Unit,
    onOverlay: (AppOverlay) -> Unit,
    modifier: Modifier = Modifier,
) {
    val showsSwitches = content.showsAppSwitches(ownPackageName)
    val screenTime = content.screenTime.takeIf { SheetAction.ScreenTime in offered }
    val showsRows = SheetAction.AddWidget in offered || SheetAction.ChangeIcon in offered ||
        screenTime != null || showsSwitches
    if (!showsRows && !content.isSuggestion) return
    Column(
        modifier.padding(horizontal = Spacing.Large).padding(top = Spacing.Small),
        verticalArrangement = Arrangement.spacedBy(Spacing.Small),
    ) {
        if (showsRows) {
            SegmentedCardGroup {
                if (SheetAction.AddWidget in offered) item { AddWidgetRow(onEvent) }
                if (SheetAction.ChangeIcon in offered) item { ChangeIconRow(onOverlay) }
                if (screenTime != null) item { ScreenTimeRow(screenTime, onEvent) }
                if (showsSwitches) item { PopupContentRow(onOverlay) }
            }
        }
        if (showsSwitches) {
            SegmentedCardGroup { appSheetSwitches(content = content, onEvent = onEvent) }
        }
        if (content.isSuggestion) {
            SegmentedCardGroup { item { DontSuggestRow(onEvent) } }
        }
    }
}

@Composable
private fun SheetOptionRow(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    summary: String? = null,
    opensSubmenu: Boolean = false,
    trailing: (@Composable () -> Unit)? = null,
) {
    SettingsNavigationRow(
        title = label,
        onClick = onClick,
        summary = summary,
        icon = rememberVectorPainter(icon),
        showChevron = opensSubmenu,
        trailingContent = trailing,
    )
}

@Composable
private fun AddWidgetRow(onEvent: (AppPopupEvent) -> Unit) {
    SheetOptionRow(
        label = stringResource(R.string.apppopup_add_widget),
        icon = Icons.Outlined.Widgets,
        onClick = { onEvent(AppPopupEvent.AddWidget) },
    )
}

@Composable
private fun ChangeIconRow(onOverlay: (AppOverlay) -> Unit) {
    SheetOptionRow(
        label = stringResource(R.string.apppopup_change_icon),
        icon = Icons.Outlined.Palette,
        onClick = { onOverlay(AppOverlay.ChangeIcon) },
        opensSubmenu = true,
    )
}

@Composable
private fun PopupContentRow(onOverlay: (AppOverlay) -> Unit) {
    SheetOptionRow(
        label = stringResource(R.string.apppopup_popup_content),
        icon = Icons.AutoMirrored.Outlined.ViewList,
        onClick = { onOverlay(AppOverlay.PopupContent) },
        opensSubmenu = true,
    )
}

/**
 * The Screen time row (parity P8): opens the system's per-app usage screen for the package, and shows today's
 * usage minutes when access is granted. Without access the row offers "Grant usage access" instead of the
 * minutes; the row itself is left out entirely when the host has no system screen to open.
 *
 * The label has priority over that button: from the large font scale on, the button moves under the row instead of
 * squeezing "Screen time" into a column of single letters.
 */
@Composable
private fun ScreenTimeRow(
    info: ScreenTimeInfo,
    onEvent: (AppPopupEvent) -> Unit,
) {
    val minutes = info.minutesToday
    val grant = @Composable {
        TextButton(
            onClick = { onEvent(AppPopupEvent.GrantUsageAccess) },
            contentPadding = PaddingValues(horizontal = Spacing.Small),
        ) {
            Text(text = stringResource(R.string.apppopup_grant_usage_access))
        }
    }
    val stacked = !info.usageAccessGranted && useActionList(LocalDensity.current.fontScale)
    val row = @Composable {
        SheetOptionRow(
            label = stringResource(R.string.apppopup_screen_time),
            icon = Icons.Outlined.Timer,
            onClick = { onEvent(AppPopupEvent.OpenScreenTime) },
            summary = if (info.usageAccessGranted && minutes != null) {
                pluralStringResource(R.plurals.apppopup_screen_time_minutes, minutes, minutes)
            } else {
                null
            },
            trailing = if (info.usageAccessGranted || stacked) null else grant,
        )
    }
    if (stacked) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.End) {
            row()
            Box(Modifier.padding(end = Spacing.Small, bottom = Spacing.Small)) { grant() }
        }
    } else {
        row()
    }
}

/**
 * A suggested app leaves the Suggested apps rows for good from here, the non-gesture way to the row's swipe and
 * its TalkBack action (parity H5).
 */
@Composable
private fun DontSuggestRow(onEvent: (AppPopupEvent) -> Unit) {
    SheetOptionRow(
        label = stringResource(R.string.apppopup_dont_suggest),
        icon = Icons.Outlined.NotInterested,
        onClick = { onEvent(AppPopupEvent.DismissSuggestion) },
    )
}

@Preview(widthDp = 360)
@Composable
private fun AppSheetOptionGroupsPreview() {
    DastLauncherTheme {
        val content = sampleApp().copy(
            isSuggestion = true,
            screenTime = ScreenTimeInfo(minutesToday = 42, usageAccessGranted = true),
        )
        AppSheetOptionGroups(
            content = content,
            offered = listOf(SheetAction.AddWidget, SheetAction.ChangeIcon, SheetAction.ScreenTime),
            ownPackageName = "",
            onEvent = {},
            onOverlay = {},
        )
    }
}

@Preview(widthDp = 360)
@Composable
private fun ScreenTimeRowPreview() {
    DastLauncherTheme {
        SegmentedCardGroup {
            item { ScreenTimeRow(ScreenTimeInfo(minutesToday = null, usageAccessGranted = false), onEvent = {}) }
        }
    }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun ScreenTimeRowLargeTextPreview() {
    DastLauncherTheme {
        SegmentedCardGroup {
            item { ScreenTimeRow(ScreenTimeInfo(minutesToday = null, usageAccessGranted = false), onEvent = {}) }
        }
    }
}
