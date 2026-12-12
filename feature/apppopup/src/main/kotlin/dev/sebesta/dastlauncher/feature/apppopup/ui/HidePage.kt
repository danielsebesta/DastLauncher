package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.apppopup.R
import dev.sebesta.dastlauncher.feature.apppopup.Visibility
import dev.sebesta.dastlauncher.feature.apppopup.logic.hideChoices

@Composable
internal fun HidePage(
    current: Visibility,
    onHide: (Visibility) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val choices = hideChoices(current)
    Column(modifier.fillMaxWidth()) {
        SheetHeader(
            header = HeaderModel(title = stringResource(R.string.apppopup_hide)),
            onClose = onCancel,
        )
        for (choice in choices) {
            PopupRow(label = choice.label(), click = RowClick(onClick = { onHide(choice) }))
        }
    }
}

@Composable
private fun Visibility.label(): String = when (this) {
    Visibility.SearchOnly -> stringResource(R.string.apppopup_hide_from_list)
    Visibility.Never -> stringResource(R.string.apppopup_hide_everywhere)
    Visibility.Shown -> stringResource(R.string.apppopup_show_in_list)
}

@Preview
@Composable
private fun HidePagePreview() {
    DastLauncherTheme {
        HidePage(current = Visibility.Shown, onHide = {}, onCancel = {})
    }
}
