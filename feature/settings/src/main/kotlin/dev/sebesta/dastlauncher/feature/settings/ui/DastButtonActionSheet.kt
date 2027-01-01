package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.DastBottomSheet
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsRadioRow
import dev.sebesta.dastlauncher.core.designsystem.component.SheetTitle
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.gestures.BoundAppProfile
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.data.settings.DastButtonAction
import dev.sebesta.dastlauncher.data.settings.DastButtonSlot
import dev.sebesta.dastlauncher.feature.settings.R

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
    DastBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        DastButtonActionContent(target, selected, lockServiceEnabled, onSelect)
    }
}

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
        verticalArrangement = Arrangement.spacedBy(Spacing.Large),
    ) {
        SheetTitle(
            text = stringResource(
                if (target == DastButtonSlot.Tap) {
                    R.string.settings_dast_picker_tap_title
                } else {
                    R.string.settings_dast_picker_swipe_title
                },
            ),
            modifier = Modifier.padding(horizontal = Spacing.Large),
        )
        val fixed = DastButtonAction.Fixed.map { DastButtonChoice.Fixed(it) }
        val choices = fixed + DastButtonChoice.App +
            listOfNotNull(
                DastButtonChoice.Fixed(DastButtonAction.Nothing).takeIf {
                    target == DastButtonSlot.SwipeUp
                },
            )
        SettingsCardGroup(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh) {
            unindexed(choices) { choice ->
                val action = (choice as? DastButtonChoice.Fixed)?.action
                val look = action?.look() ?: DastButtonAction.OpenApp(placeholderApp).look()
                val lockedOut = action == DastButtonAction.LockScreen && !lockServiceEnabled
                val summary = if (lockedOut) R.string.settings_gesture_needs_lock_service else look.description
                SettingsRadioRow(
                    title = stringResource(look.title),
                    summary = summary?.let { stringResource(it) },
                    selected = if (action == null) selected is DastButtonAction.OpenApp else action == selected,
                    onClick = { onSelect(choice) },
                    leadingContent = { Icon(imageVector = look.icon, contentDescription = null) },
                )
            }
        }
    }
}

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
