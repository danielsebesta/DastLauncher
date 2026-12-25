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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.component.DastBottomSheet
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsNavigationRow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.model.ModeActivation
import dev.sebesta.dastlauncher.feature.home.ModeOption
import dev.sebesta.dastlauncher.feature.home.ModeSwitcherState
import dev.sebesta.dastlauncher.feature.home.R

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
        icon = rememberVectorPainter(Icons.Outlined.Layers),
        showChevron = true,
    )
}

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
    DastBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        ModeSwitcherContent(state = state, onChoose = onChoose)
    }
}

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
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            val detail = listOfNotNull(activeSummary, summary).joinToString(" · ")
            ModeRowDetail(detail)
        }
    }
}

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
