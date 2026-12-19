package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsNavigationRow
import dev.sebesta.dastlauncher.core.designsystem.systembars.sheetPropertiesOverScreen
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.model.ModeActivation
import dev.sebesta.dastlauncher.feature.home.ModeOption
import dev.sebesta.dastlauncher.feature.home.ModeSwitcherState
import dev.sebesta.dastlauncher.feature.home.R

/*
 * The home-menu mode switcher (D9/D10): one row naming the active mode and
 * why it is active, opening a radio sheet whose selection is the manual
 * pin — Automatic, or one mode pinned until Automatic is chosen again. The
 * radio never moves on its own when a schedule or NFC tag activates a mode;
 * that is said in words beside the mode, never by colour or radio alone.
 *
 * TalkBack: the sheet is one selectable group, each row a single
 * RadioButton target whose label carries the name and the active reason.
 * Text wraps at 200% font and the sheet scrolls; start/end padding and the
 * radio at the start edge mirror in RTL. Motion is the sheet's stock
 * spring plus motion-scheme springs for the summary; reduced motion snaps.
 * Nothing linear, no invented tween.
 */

/** "Mode: Work ▸" in the home menu; only shown while at least one mode exists. */
@Composable
internal fun ModeSwitcherRow(
    state: ModeSwitcherState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeName = state.activeModeName
        ?: stringResource(R.string.home_mode_automatic_option)
    SettingsNavigationRow(
        title = stringResource(R.string.home_mode_switcher, activeName),
        summary = modeSwitcherSummary(state),
        onClick = onClick,
        modifier = modifier,
        showChevron = true,
    )
}

/** Why the active mode is active, in words: pinned, NFC, schedule, or automatic. */
@Composable
internal fun modeSwitcherSummary(state: ModeSwitcherState): String = when {
    state.activeModeId == null -> stringResource(R.string.home_mode_automatic_summary)

    state.activeActivation == ModeActivation.Manual ->
        stringResource(R.string.home_mode_active_manual)

    state.activeActivation == ModeActivation.Nfc ->
        stringResource(R.string.home_mode_active_nfc)

    state.activeActivation == ModeActivation.Schedule ->
        stringResource(R.string.home_mode_active_schedule)

    else -> stringResource(R.string.home_mode_active)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ModeSwitcherSheet(
    state: ModeSwitcherState,
    onChoose: (String?) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    ModalBottomSheet(
        properties = sheetPropertiesOverScreen(),
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = BottomSheetDefaults.ExpandedShape,
    ) {
        ModeSwitcherContent(state = state, onChoose = onChoose)
    }
}

/** Sheet body without the modal wrapper, for previews and goldens. */
@Composable
internal fun ModeSwitcherContent(
    state: ModeSwitcherState,
    onChoose: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = Spacing.Large, vertical = Spacing.Medium)
            .selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(Spacing.Small),
    ) {
        Text(
            text = stringResource(R.string.home_mode_switcher_title),
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.titleMedium,
        )
        ModeRadioRow(
            title = stringResource(R.string.home_mode_automatic_option),
            summary = stringResource(R.string.home_mode_automatic_summary),
            selected = state.manualModeId == null,
            activeSummary = if (state.activeModeId == null) {
                stringResource(R.string.home_mode_active)
            } else {
                null
            },
            onClick = { onChoose(null) },
        )
        state.modes.forEach { mode ->
            ModeRadioRow(
                title = mode.name,
                summary = if (state.manualModeId == mode.id) {
                    stringResource(R.string.home_mode_pinned_summary)
                } else {
                    null
                },
                selected = state.manualModeId == mode.id,
                activeSummary = if (state.activeModeId == mode.id) {
                    modeSwitcherSummary(state)
                } else {
                    null
                },
                onClick = { onChoose(mode.id) },
            )
        }
    }
}

@Composable
private fun ModeRadioRow(
    title: String,
    summary: String?,
    selected: Boolean,
    activeSummary: String?,
    onClick: () -> Unit,
) {
    val label = listOfNotNull(title, activeSummary, summary).joinToString(", ")
    Row(
        Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = MIN_TOUCH_TARGET)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .semantics(mergeDescendants = true) { contentDescription = label }
            .padding(vertical = Spacing.Small),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.Medium),
    ) {
        RadioButton(selected = selected, onClick = null)
        Column(Modifier.weight(1f)) {
            // No maxLines: a long mode name wraps at 200% font instead of
            // truncating the Active marker away.
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            val detail = listOfNotNull(activeSummary, summary).joinToString(" · ")
            ModeRowDetail(detail)
        }
    }
}

/** The why-line under a radio row, springing in and out; reduced motion snaps. */
@Composable
private fun ModeRowDetail(detail: String) {
    if (DastTheme.reducedMotion) {
        if (detail.isNotEmpty()) ModeRowDetailText(detail)
        return
    }
    AnimatedVisibility(
        visible = detail.isNotEmpty(),
        enter = fadeIn(MaterialTheme.motionScheme.defaultEffectsSpec()) +
            expandVertically(MaterialTheme.motionScheme.defaultSpatialSpec()),
        exit = fadeOut(MaterialTheme.motionScheme.defaultEffectsSpec()) +
            shrinkVertically(MaterialTheme.motionScheme.defaultSpatialSpec()),
        label = "mode row detail",
    ) {
        ModeRowDetailText(detail)
    }
}

@Composable
private fun ModeRowDetailText(detail: String) {
    Text(
        text = detail,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

private val MIN_TOUCH_TARGET = 48.dp

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun ModeSwitcherContentPreview() {
    DastLauncherTheme {
        ModeSwitcherContent(
            state = ModeSwitcherState(
                modes = listOf(ModeOption("work", "Work"), ModeOption("evening", "Evening")),
                manualModeId = null,
                activeModeId = "work",
                activeModeName = "Work",
                activeActivation = ModeActivation.Schedule,
                open = true,
            ),
            onChoose = {},
        )
    }
}
