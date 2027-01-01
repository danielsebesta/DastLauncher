package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.SegmentedCardGroup
import dev.sebesta.dastlauncher.core.designsystem.component.SegmentedCardGroupScope
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsNavigationRow
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsSwitchRow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.apppopup.PopupContentBlock
import dev.sebesta.dastlauncher.feature.apppopup.PopupContentChoice
import dev.sebesta.dastlauncher.feature.apppopup.R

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
        Column(
            modifier = Modifier.padding(
                horizontal = Spacing.Large,
            ).padding(top = Spacing.Small, bottom = Spacing.Large),
            verticalArrangement = Arrangement.spacedBy(Spacing.Small),
        ) {
            SegmentedCardGroup {
                blockSwitch(R.string.apppopup_popup_widget, PopupContentBlock.Widget, choice, onChoice)
                blockSwitch(R.string.apppopup_popup_notifications, PopupContentBlock.Notifications, choice, onChoice)
                blockSwitch(R.string.apppopup_popup_shortcuts, PopupContentBlock.Shortcuts, choice, onChoice)
            }
            if (!choice.isDefault) {
                SegmentedCardGroup {
                    item {
                        SettingsNavigationRow(
                            title = stringResource(R.string.apppopup_popup_content_reset),
                            onClick = { onChoice(emptySet()) },
                        )
                    }
                }
            }
        }
    }
}

private fun SegmentedCardGroupScope.blockSwitch(
    titleRes: Int,
    block: PopupContentBlock,
    choice: PopupContentChoice,
    onChoice: (Set<PopupContentBlock>) -> Unit,
) {
    item {
        SettingsSwitchRow(
            title = stringResource(titleRes),
            checked = choice.shows(block),
            onCheckedChange = { onChoice(choice.withVisible(block, it).hidden) },
        )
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
