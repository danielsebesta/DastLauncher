package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.gestures.BoundAppProfile
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.data.settings.DastButtonAction
import dev.sebesta.dastlauncher.data.settings.DastButtonSlot
import dev.sebesta.dastlauncher.feature.settings.R

/**
 * The picker behind the Dast Button's tap and swipe-up rows: every action with its icon and one line on what it
 * does. Lock screen stays listed while its service is off, but cannot be picked, and says how to turn it on; only
 * the swipe up may run nothing. "An app" continues into the app picker.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DastButtonActionSheet(
    target: DastButtonSlot,
    selected: DastButtonAction,
    lockServiceEnabled: Boolean,
    onSelect: (DastButtonChoice) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = BottomSheetDefaults.ExpandedShape,
    ) {
        DastButtonActionContent(target, selected, lockServiceEnabled, onSelect)
    }
}

/** The sheet body without the modal wrapper, for previews and goldens. */
@Composable
internal fun DastButtonActionContent(
    target: DastButtonSlot,
    selected: DastButtonAction,
    lockServiceEnabled: Boolean,
    onSelect: (DastButtonChoice) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(vertical = Spacing.Medium),
        verticalArrangement = Arrangement.spacedBy(Spacing.Small),
    ) {
        Text(
            text = stringResource(
                if (target == DastButtonSlot.Tap) {
                    R.string.settings_dast_picker_tap_title
                } else {
                    R.string.settings_dast_picker_swipe_title
                },
            ),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = Spacing.Large).semantics { heading() },
        )
        val fixed = DastButtonAction.Fixed.map { DastButtonChoice.Fixed(it) }
        val choices = fixed + DastButtonChoice.App +
            listOfNotNull(
                DastButtonChoice.Fixed(DastButtonAction.Nothing).takeIf {
                    target == DastButtonSlot.SwipeUp
                },
            )
        choices.forEach { choice ->
            val action = (choice as? DastButtonChoice.Fixed)?.action
            val look = action?.look() ?: DastButtonAction.OpenApp(placeholderApp).look()
            val lockedOut = action == DastButtonAction.LockScreen && !lockServiceEnabled
            DastButtonChoiceRow(
                look = look,
                selected = if (action == null) selected is DastButtonAction.OpenApp else action == selected,
                enabled = !lockedOut,
                description = stringResource(
                    if (lockedOut) R.string.settings_dast_action_lock_screen_off else look.description,
                ),
                onClick = { onSelect(choice) },
            )
        }
    }
}

@Composable
private fun DastButtonChoiceRow(
    look: DastButtonActionLook,
    selected: Boolean,
    enabled: Boolean,
    description: String,
    onClick: () -> Unit,
) {
    ListItem(
        headlineContent = { Text(stringResource(look.title)) },
        supportingContent = { Text(description) },
        leadingContent = { Icon(imageVector = look.icon, contentDescription = null) },
        trailingContent = { RadioButton(selected = selected, onClick = null, enabled = enabled) },
        modifier = Modifier.selectable(
            selected = selected,
            enabled = enabled,
            role = Role.RadioButton,
            onClick = onClick,
        ),
    )
}

/** Only the look of an app action is read, and it does not depend on which app. */
private val placeholderApp = GestureAction.OpenApp("", "", BoundAppProfile.Personal)

@Preview(widthDp = 360, heightDp = 1200)
@Composable
private fun DastButtonActionContentPreview() {
    DastLauncherTheme {
        DastButtonActionContent(
            target = DastButtonSlot.SwipeUp,
            selected = DastButtonAction.Camera,
            lockServiceEnabled = false,
            onSelect = {},
        )
    }
}
