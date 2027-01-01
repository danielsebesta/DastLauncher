package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DoNotDisturbOn
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.DastBottomSheet
import dev.sebesta.dastlauncher.core.designsystem.component.SegmentedCardGroup
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsNavigationRow
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsRadioRow
import dev.sebesta.dastlauncher.core.designsystem.component.SheetTitle
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.model.LauncherModes
import dev.sebesta.dastlauncher.core.model.ModeActivation
import dev.sebesta.dastlauncher.core.model.ModeAutomation
import dev.sebesta.dastlauncher.core.ui.modes.ModePreviewButton
import dev.sebesta.dastlauncher.core.ui.modes.ModeRowIcon
import dev.sebesta.dastlauncher.core.ui.rememberClockTime
import dev.sebesta.dastlauncher.data.icons.AppIcon
import dev.sebesta.dastlauncher.feature.home.ModeOption
import dev.sebesta.dastlauncher.feature.home.ModeSwitcherState
import dev.sebesta.dastlauncher.feature.home.R
import java.time.Duration

@Composable
internal fun ModeSwitcherRow(
    state: ModeSwitcherState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SettingsNavigationRow(
        title = stringResource(
            R.string.home_mode_switcher,
            state.activeModeName ?: stringResource(R.string.home_mode_none),
        ),
        summary = modeSwitcherSummary(state),
        onClick = onClick,
        modifier = modifier,
        icon = rememberVectorPainter(Icons.Outlined.Layers),
    )
}

@Composable
internal fun modeSwitcherSummary(state: ModeSwitcherState): String? = when {
    state.activeModeId == null && state.manualModeId == LauncherModes.NO_MODE ->
        stringResource(R.string.home_mode_none_summary)

    state.activeModeId == null -> null

    state.activeActivation == ModeActivation.Manual ->
        state.activeEndsAt?.let { stringResource(R.string.home_mode_active_until, rememberClockTime(it)) }
            ?: stringResource(R.string.home_mode_active_manual)

    state.activeActivation == ModeActivation.Nfc ->
        stringResource(R.string.home_mode_active_nfc)

    state.activeActivation == ModeActivation.DoNotDisturb ->
        stringResource(R.string.home_mode_active_dnd)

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
    onTimer: (String, Duration) -> Unit,
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    DastBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        ModeSwitcherContent(state = state, onChoose = onChoose, onTimer = onTimer)
    }
}

@Composable
internal fun ModeSwitcherContent(
    state: ModeSwitcherState,
    onChoose: (String?) -> Unit,
    modifier: Modifier = Modifier,
    onTimer: ((String, Duration) -> Unit)? = null,
) {
    val automatic = state.automation != ModeAutomation.None
    val pinnedSummary = stringResource(R.string.home_mode_pinned_summary)
    val activeSummary = modeSwitcherSummary(state)
    Column(
        modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = Spacing.Large, vertical = Spacing.Medium),
        verticalArrangement = Arrangement.spacedBy(Spacing.Large),
    ) {
        SheetTitle(text = stringResource(R.string.home_mode_switcher_title))
        if (onTimer != null && state.modes.isNotEmpty()) ModeTimerRow(state.modes, onTimer)
        SegmentedCardGroup(Modifier.selectableGroup()) {
            item { NoModeRow(state, automatic, onChoose) }
            state.modes.forEach { mode ->
                val pinned = state.manualModeId == mode.id && state.activeEndsAt == null
                item {
                    SettingsRadioRow(
                        title = mode.name,
                        summary = if (pinned) pinnedSummary else activeSummary.takeIf { state.activeModeId == mode.id },
                        selected = state.manualModeId == mode.id || (!automatic && state.activeModeId == mode.id),
                        leadingContent = {
                            mode.previewMode?.let { preview ->
                                ModePreviewButton(preview, source = {
                                    state.previewSource
                                }, onActivate = onChoose) { app ->
                                    AppIcon(
                                        app.id,
                                        app.label,
                                        size = DastTheme.listDensity.iconSize,
                                        desaturated = app.isSuspended,
                                    )
                                }
                            }
                        },
                        onClick = { onChoose(mode.id) },
                    )
                }
            }
            if (automatic) {
                item {
                    SettingsRadioRow(
                        title = stringResource(state.automation.followLabel()),
                        selected = state.manualModeId == null,
                        leadingContent = { ModeRowIcon(state.automation.followIcon()) },
                        onClick = { onChoose(null) },
                    )
                }
            }
        }
    }
}

@Composable
private fun NoModeRow(state: ModeSwitcherState, automatic: Boolean, onChoose: (String?) -> Unit) {
    SettingsRadioRow(
        title = stringResource(R.string.home_mode_none),
        summary = stringResource(R.string.home_mode_none_summary).takeIf { automatic },
        selected = state.manualModeId == LauncherModes.NO_MODE || (!automatic && state.activeModeId == null),
        leadingContent = { ModeRowIcon(Icons.Outlined.Home) },
        onClick = { onChoose(LauncherModes.NO_MODE) },
    )
}

private fun ModeAutomation.followIcon(): ImageVector = when (this) {
    ModeAutomation.DoNotDisturb -> Icons.Outlined.DoNotDisturbOn
    else -> Icons.Outlined.Schedule
}

private fun ModeAutomation.followLabel(): Int = when (this) {
    ModeAutomation.DoNotDisturb -> R.string.home_mode_follow_dnd
    else -> R.string.home_mode_follow_schedule
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun ModeSwitcherContentPreview() {
    DastLauncherTheme {
        ModeSwitcherContent(
            state = ModeSwitcherState(
                modes = listOf(ModeOption("work", "Work"), ModeOption("evening", "Evening")),
                automation = ModeAutomation.Schedule,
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
