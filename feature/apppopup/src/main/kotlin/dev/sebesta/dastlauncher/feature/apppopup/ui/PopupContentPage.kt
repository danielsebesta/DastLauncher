package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsSwitchRow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.apppopup.PopupContentBlock
import dev.sebesta.dastlauncher.feature.apppopup.PopupContentChoice
import dev.sebesta.dastlauncher.feature.apppopup.R

/**
 * The "Popup content" page of the app sheet (parity P9): one switch per block the Row popup can show. A switch on
 * means the block shows; the whole override is written at once and "Reset to default" clears it. The page stays
 * open so the switches keep their place while the popup behind it updates.
 */
@Composable
internal fun PopupContentPage(
    choice: PopupContentChoice,
    onChoice: (Set<PopupContentBlock>) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth()) {
        SheetHeader(
            header = HeaderModel(title = stringResource(R.string.apppopup_popup_content)),
            onClose = onCancel,
        )
        Column(Modifier.fillMaxWidth().padding(horizontal = Spacing.Large)) {
            SettingsSwitchRow(
                title = stringResource(R.string.apppopup_popup_widget),
                summary = stringResource(R.string.apppopup_popup_widget_summary),
                checked = choice.shows(PopupContentBlock.Widget),
                onCheckedChange = { onChoice(choice.withVisible(PopupContentBlock.Widget, it).hidden) },
            )
            SettingsSwitchRow(
                title = stringResource(R.string.apppopup_popup_notifications),
                summary = stringResource(R.string.apppopup_popup_notifications_summary),
                checked = choice.shows(PopupContentBlock.Notifications),
                onCheckedChange = { onChoice(choice.withVisible(PopupContentBlock.Notifications, it).hidden) },
            )
            SettingsSwitchRow(
                title = stringResource(R.string.apppopup_popup_shortcuts),
                summary = stringResource(R.string.apppopup_popup_shortcuts_summary),
                checked = choice.shows(PopupContentBlock.Shortcuts),
                onCheckedChange = { onChoice(choice.withVisible(PopupContentBlock.Shortcuts, it).hidden) },
            )
        }
        if (!choice.isDefault) {
            PopupRow(
                label = stringResource(R.string.apppopup_popup_content_reset),
                click = RowClick(onClick = { onChoice(emptySet()) }),
            )
        }
    }
}

@Preview
@Composable
private fun PopupContentPagePreview() {
    DastLauncherTheme {
        PopupContentPage(
            choice = PopupContentChoice(hidden = setOf(PopupContentBlock.Notifications)),
            onChoice = {},
            onCancel = {},
        )
    }
}
