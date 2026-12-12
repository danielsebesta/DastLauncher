package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.apppopup.R
import dev.sebesta.dastlauncher.feature.apppopup.ShortcutCreation

@Composable
internal fun CreateShortcutPage(
    creations: List<ShortcutCreation>,
    onCreate: (String) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth()) {
        SheetHeader(
            header = HeaderModel(title = stringResource(R.string.apppopup_create_shortcut)),
            onClose = onCancel,
        )
        for (creation in creations) {
            PopupRow(label = creation.label, click = RowClick(onClick = { onCreate(creation.id) }))
        }
    }
}

@Preview
@Composable
private fun CreateShortcutPagePreview() {
    DastLauncherTheme {
        CreateShortcutPage(
            creations = listOf(
                ShortcutCreation(id = "dial", label = "Direct dial"),
                ShortcutCreation(id = "message", label = "Direct message"),
            ),
            onCreate = {},
            onCancel = {},
        )
    }
}
