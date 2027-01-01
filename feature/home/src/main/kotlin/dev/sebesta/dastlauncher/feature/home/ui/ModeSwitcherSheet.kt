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
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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
import dev.sebesta.dastlauncher.core.model.ModeActivation
import dev.sebesta.dastlauncher.core.ui.modes.ModePreviewButton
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
    val automaticActive = stringResource(R.string.home_mode_active).takeIf { state.activeModeId == null }
    val automaticSummary = stringResource(R.string.home_mode_automatic_summary)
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
            item {
                SettingsRadioRow(
                    title = stringResource(R.string.home_mode_automatic_option),
                    summary = modeRowDetail(automaticActive, automaticSummary),
                    selected = state.manualModeId == null,
                    onClick = { onChoose(null) },
                )
            }
            state.modes.forEach { mode ->
                item {
                    SettingsRadioRow(
                        title = mode.name,
                        summary = modeRowDetail(
                            activeSummary.takeIf { state.activeModeId == mode.id },
                            pinnedSummary.takeIf { state.manualModeId == mode.id && state.activeEndsAt == null },
                        ),
                        selected = state.manualModeId == mode.id,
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
        }
    }
}

private fun modeRowDetail(active: String?, summary: String?): String? =
    listOfNotNull(active, summary).joinToString(" · ").ifEmpty { null }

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
