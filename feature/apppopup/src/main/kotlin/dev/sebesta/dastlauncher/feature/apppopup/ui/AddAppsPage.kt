package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.feature.apppopup.AppCandidate
import dev.sebesta.dastlauncher.feature.apppopup.R
import dev.sebesta.dastlauncher.feature.apppopup.logic.addableApps

@Composable
internal fun AddAppsPage(
    candidates: List<AppCandidate>,
    onMembership: (String, Boolean) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val apps = addableApps(candidates)
    Column(modifier.fillMaxWidth()) {
        SheetHeader(
            header = HeaderModel(title = stringResource(R.string.apppopup_add_apps)),
            onClose = onCancel,
        )
        for (app in apps) {
            CandidateRow(app = app, onMembership = { member -> onMembership(app.id, member) })
        }
    }
}

@Composable
private fun CandidateRow(
    app: AppCandidate,
    onMembership: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = Sizes.AppRowMinHeight)
            .clip(MaterialTheme.shapes.large)
            .toggleable(value = app.selected, role = Role.Checkbox, onValueChange = onMembership)
            .padding(horizontal = Spacing.Large, vertical = Spacing.Small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LetterIcon(label = app.name, profile = app.profile)
        Text(
            text = app.name,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = Spacing.Medium),
            style = MaterialTheme.typography.bodyLarge,
        )
        Checkbox(checked = app.selected, onCheckedChange = null)
    }
}

@Preview
@Composable
private fun AddAppsPagePreview() {
    DastLauncherTheme {
        AddAppsPage(
            candidates = listOf(
                AppCandidate(id = "maps", name = "Maps", profile = ProfileKind.Personal, selected = true),
            ),
            onMembership = { _, _ -> },
            onCancel = {},
        )
    }
}
