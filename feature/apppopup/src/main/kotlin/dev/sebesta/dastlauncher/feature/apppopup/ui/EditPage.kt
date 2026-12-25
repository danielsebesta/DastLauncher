package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.R
import dev.sebesta.dastlauncher.feature.apppopup.logic.NameCommit
import dev.sebesta.dastlauncher.feature.apppopup.logic.commitAppName

@Composable
internal fun EditPage(
    request: EditRequest,
    onEvent: (AppPopupEvent) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
    onAdjustIcon: (() -> Unit)? = null,
    icon: (@Composable () -> Unit)? = null,
) {
    val initial = request.name.take(request.maxLength)
    var field by rememberSaveable(request.name, stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(initial, TextRange(0, initial.length)))
    }
    val commit = {
        when (val result = commitAppName(field.text)) {
            is NameCommit.Rename -> onEvent(AppPopupEvent.Rename(result.name))
            NameCommit.Reset -> onEvent(AppPopupEvent.ResetName)
        }
        onCancel()
    }
    Column(modifier.fillMaxWidth()) {
        SheetHeader(
            header = HeaderModel(title = stringResource(R.string.apppopup_edit)),
            onClose = onCancel,
            takeFocus = false,
        )
        EditIcon(request = request, onEvent = onEvent, onAdjustIcon = onAdjustIcon, icon = icon)
        NameField(
            value = field,
            onValueChange = { field = it },
            placeholder = request.placeholder,
            maxLength = request.maxLength,
            onDone = commit,
            modifier = Modifier.padding(horizontal = Spacing.Large, vertical = Spacing.Small),
        )
        if (request.allowResetName) {
            EditTextButton(text = stringResource(R.string.apppopup_reset_name)) {
                onEvent(AppPopupEvent.ResetName)
                val restored = request.placeholder.take(request.maxLength)
                field = TextFieldValue(restored, TextRange(0, restored.length))
            }
        }
        Button(
            onClick = commit,
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.Large),
        ) {
            Text(text = stringResource(R.string.apppopup_done))
        }
    }
}

@Composable
private fun EditIcon(
    request: EditRequest,
    onEvent: (AppPopupEvent) -> Unit,
    onAdjustIcon: (() -> Unit)?,
    icon: (@Composable () -> Unit)?,
) {
    val changeIcon = stringResource(R.string.apppopup_change_icon)
    val iconModifier = if (request.canChangeIcon) {
        Modifier
            .semantics { contentDescription = changeIcon }
            .clip(MaterialTheme.shapes.medium)
            .clickable(role = Role.Button, onClick = { onEvent(AppPopupEvent.ChangeIcon) })
    } else {
        Modifier
    }
    Column {
        Box(
            modifier = Modifier
                .padding(horizontal = Spacing.Medium)
                .then(iconModifier)
                .size(Sizes.MinTouchTarget),
            contentAlignment = Alignment.Center,
        ) {
            if (icon == null) LetterIcon(label = request.iconLabel, profile = request.profile) else icon()
        }
        if (request.canChangeIcon && onAdjustIcon != null) {
            EditTextButton(text = stringResource(R.string.apppopup_adjust_icon), onClick = onAdjustIcon)
        }
        if (request.hasCustomIcon) {
            EditTextButton(
                text = stringResource(R.string.apppopup_reset_icon),
                onClick = { onEvent(AppPopupEvent.ResetIcon) },
            )
        }
    }
}

@Composable
private fun EditTextButton(text: String, onClick: () -> Unit) {
    TextButton(onClick = onClick, modifier = Modifier.padding(start = Spacing.ExtraSmall)) { Text(text = text) }
}

@Preview
@Composable
private fun EditPagePreview() {
    DastLauncherTheme {
        EditPage(
            request = EditRequest(
                name = "Pošta",
                placeholder = "Gmail",
                iconLabel = "Pošta",
                profile = ProfileKind.Personal,
                hasCustomIcon = true,
            ),
            onEvent = {},
            onCancel = {},
        )
    }
}
