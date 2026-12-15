package dev.sebesta.dastlauncher.pin

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.R
import dev.sebesta.dastlauncher.core.designsystem.component.AppIconContainer
import dev.sebesta.dastlauncher.core.designsystem.component.StatusTag
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.data.shortcuts.PinProfileKind
import dev.sebesta.dastlauncher.data.shortcuts.PinRequestKind
import dev.sebesta.dastlauncher.data.shortcuts.PinSheet
import dev.sebesta.dastlauncher.data.shortcuts.PinSheetVariant

/** The confirmation of one incoming pin request, as a modal sheet over the app that asked for it (rule 41). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PinRequestSheet(
    state: PinRequestUiState,
    onEvent: (PinRequestUiEvent) -> Unit,
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    ModalBottomSheet(
        onDismissRequest = { onEvent(PinRequestUiEvent.Cancel) },
        sheetState = sheetState,
        shape = BottomSheetDefaults.ExpandedShape,
    ) {
        PinRequestContent(
            state = state,
            onEvent = onEvent,
            modifier = Modifier.navigationBarsPadding(),
        )
    }
}

@Composable
internal fun PinRequestContent(
    state: PinRequestUiState,
    onEvent: (PinRequestUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val sheet = state.sheet ?: return
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.ExtraLarge, vertical = Spacing.Large),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.Small),
    ) {
        PinRequestIcon(icon = state.icon, label = sheet.label)
        Text(
            text = sheet.label,
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(R.string.pin_request_from_app, sheet.requestingAppLabel),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        if (sheet.profileKind == PinProfileKind.Work) {
            StatusTag(text = stringResource(R.string.pin_request_work_profile))
        }
        Text(
            text = stringResource(sheet.variant.message),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
        )
        PinRequestActions(variant = sheet.variant, onEvent = onEvent)
    }
}

/** "Add" and "Cancel" while there is a choice; a single "Close" once the sheet only reports what happened. */
@Composable
private fun PinRequestActions(
    variant: PinSheetVariant,
    onEvent: (PinRequestUiEvent) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = Spacing.Medium),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.Small),
    ) {
        when (variant) {
            PinSheetVariant.Confirm -> {
                Button(
                    onClick = { onEvent(PinRequestUiEvent.Add) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(text = stringResource(R.string.pin_request_add))
                }
                TextButton(
                    onClick = { onEvent(PinRequestUiEvent.Cancel) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(text = stringResource(R.string.pin_request_cancel))
                }
            }

            PinSheetVariant.AlreadyInFavourites,
            PinSheetVariant.CannotAddAnymore,
            PinSheetVariant.PrivateSpaceRefused,
            -> Button(
                onClick = { onEvent(PinRequestUiEvent.Close) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = stringResource(R.string.pin_request_close))
            }
        }
    }
}

/** The shortcut's own icon, or its first letter when the app published none. Decorative: the label is right below. */
@Composable
private fun PinRequestIcon(
    icon: ImageBitmap?,
    label: String,
    modifier: Modifier = Modifier,
) {
    AppIconContainer(modifier = modifier, size = Sizes.AppIconLarge, clip = false) {
        if (icon == null) {
            LetterPlate(label = label)
        } else {
            Image(bitmap = icon, contentDescription = null, modifier = Modifier.fillMaxSize())
        }
    }
}

@Composable
private fun LetterPlate(label: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceContainerHighest, CircleShape),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(text = label.take(1).uppercase(), style = MaterialTheme.typography.titleMedium)
    }
}

@get:StringRes
private val PinSheetVariant.message: Int
    get() = when (this) {
        PinSheetVariant.Confirm -> R.string.pin_request_title
        PinSheetVariant.AlreadyInFavourites -> R.string.pin_request_already_pinned
        PinSheetVariant.CannotAddAnymore -> R.string.pin_request_cannot_add
        PinSheetVariant.PrivateSpaceRefused -> R.string.pin_request_private_space
    }

private val previewSheet = PinSheet(
    variant = PinSheetVariant.Confirm,
    kind = PinRequestKind.Shortcut,
    label = "Example site",
    requestingAppLabel = "Browser",
    profileKind = PinProfileKind.Personal,
)

@Preview(widthDp = 360, heightDp = 400)
@Composable
private fun PinRequestContentPreview() {
    DastLauncherTheme {
        PinRequestContent(state = PinRequestUiState(sheet = previewSheet), onEvent = {})
    }
}

@Preview(widthDp = 360, heightDp = 400)
@Composable
private fun PinRequestContentWorkPreview() {
    DastLauncherTheme {
        PinRequestContent(
            state = PinRequestUiState(sheet = previewSheet.copy(profileKind = PinProfileKind.Work)),
            onEvent = {},
        )
    }
}

@Preview(widthDp = 360, heightDp = 400)
@Composable
private fun PinRequestContentAlreadyPinnedPreview() {
    DastLauncherTheme {
        PinRequestContent(
            state = PinRequestUiState(
                sheet = previewSheet.copy(variant = PinSheetVariant.AlreadyInFavourites),
            ),
            onEvent = {},
        )
    }
}

@Preview(widthDp = 360, heightDp = 400)
@Composable
private fun PinRequestContentPrivateSpacePreview() {
    DastLauncherTheme {
        PinRequestContent(
            state = PinRequestUiState(
                sheet = previewSheet.copy(
                    profileKind = PinProfileKind.Private,
                    variant = PinSheetVariant.PrivateSpaceRefused,
                ),
            ),
            onEvent = {},
        )
    }
}
