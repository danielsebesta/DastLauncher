package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SwipeUp
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import dev.sebesta.dastlauncher.core.designsystem.component.ConnectedButtonGroup
import dev.sebesta.dastlauncher.core.designsystem.component.SegmentedCardGroup
import dev.sebesta.dastlauncher.core.designsystem.component.SegmentedCardGroupScope
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsNavigationRow
import dev.sebesta.dastlauncher.core.designsystem.motion.spatialSlideInHorizontally
import dev.sebesta.dastlauncher.core.designsystem.motion.spatialSlideOutHorizontally
import dev.sebesta.dastlauncher.core.designsystem.systembars.sheetPropertiesOverScreen
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.data.settings.DastButtonAction
import dev.sebesta.dastlauncher.data.settings.DastButtonSlot
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.dastbutton.DastButtonState
import dev.sebesta.dastlauncher.feature.home.dastbutton.DastQuickPick
import dev.sebesta.dastlauncher.feature.home.dastbutton.appNamedBy
import dev.sebesta.dastlauncher.feature.home.dastbutton.quickPick

/**
 * The Dast Button's quick pick, opened by a long-press on the button or by its TalkBack action: a switch between the
 * tap and the swipe up, then every action that slot can take with the one in use marked. A pick is reported at once
 * through [onPick] and the host closes the sheet; the full picker, with every app and any app's shortcuts, stays in
 * Settings behind [onMoreInSettings].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DastQuickPickSheet(
    state: DastButtonState,
    onPick: (DastButtonSlot, DastButtonAction) -> Unit,
    onMoreInSettings: () -> Unit,
    onDismiss: () -> Unit,
    initialSlot: DastButtonSlot = DastButtonSlot.Tap,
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
        DastQuickPickContent(
            state = state,
            onPick = onPick,
            onMoreInSettings = onMoreInSettings,
            initialSlot = initialSlot,
        )
    }
}

/** Sheet body without the modal wrapper, for previews, tests and goldens. */
@Composable
internal fun DastQuickPickContent(
    state: DastButtonState,
    onPick: (DastButtonSlot, DastButtonAction) -> Unit,
    onMoreInSettings: () -> Unit,
    modifier: Modifier = Modifier,
    initialSlot: DastButtonSlot = DastButtonSlot.Tap,
) {
    var slot by rememberSaveable { mutableStateOf(initialSlot) }
    Column(
        modifier
            .fillMaxWidth()
            .testTag(HomeTestTags.DAST_CHOOSER)
            // The navigation bar inset is inside the scroll, so the list runs to the sheet's edge and its last row
            // scrolls clear of the bar instead of being cut at the bar's top edge.
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = Spacing.Large, vertical = Spacing.Medium),
        verticalArrangement = Arrangement.spacedBy(Spacing.Large),
    ) {
        Text(
            text = stringResource(R.string.home_dast_chooser_title),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.semantics { heading() },
        )
        ConnectedButtonGroup(
            options = DastButtonSlot.entries,
            selected = slot,
            onSelect = { slot = it },
            label = { stringResource(it.nameRes()) },
            icon = { option, _ -> Icon(imageVector = option.icon(), contentDescription = null) },
            compact = true,
        )
        val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
        val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
        // The rows travel the way the switch moved: towards the end for the swipe-up slot, back towards the
        // start for the tap slot, mirrored in RTL so the travel always matches the switch under the finger.
        val towardsEnd = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1 else 1
        AnimatedContent(
            targetState = slot,
            transitionSpec = {
                val direction = if (targetState == DastButtonSlot.SwipeUp) towardsEnd else -towardsEnd
                spatialSlideInHorizontally(effects, spatial) { fullWidth ->
                    direction * fullWidth / SLIDE_DIVISOR
                } togetherWith
                    spatialSlideOutHorizontally(effects, spatial) { fullWidth ->
                        -direction * fullWidth / SLIDE_DIVISOR
                    }
            },
            label = "dast quick pick slot",
        ) { selectedSlot ->
            SegmentedCardGroup {
                quickPickRows(state, state.quickPick(selectedSlot)) { onPick(selectedSlot, it) }
            }
        }
        SegmentedCardGroup {
            item {
                SettingsNavigationRow(
                    title = stringResource(R.string.home_dast_chooser_more),
                    onClick = onMoreInSettings,
                    icon = rememberVectorPainter(Icons.Outlined.Settings),
                )
            }
        }
    }
}

private fun SegmentedCardGroupScope.quickPickRows(
    state: DastButtonState,
    pick: DastQuickPick,
    onPick: (DastButtonAction) -> Unit,
) {
    pick.choices.forEach { action ->
        item {
            val inUse = action == pick.current
            val inUseText = stringResource(R.string.home_dast_chooser_current)
            SettingsNavigationRow(
                title = action.label(app = state.appNamedBy(action)),
                onClick = { onPick(action) },
                modifier = Modifier.semantics { if (inUse) stateDescription = inUseText },
                summary = inUseText.takeIf { inUse },
                showChevron = false,
                highlighted = inUse,
                leadingContent = {
                    DastActionIcon(action = action, app = state.appNamedBy(action), torchOn = null)
                },
                trailingContent = if (inUse) {
                    {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(Sizes.RowIcon),
                        )
                    }
                } else {
                    null
                },
            )
        }
    }
}

private fun DastButtonSlot.icon(): ImageVector = when (this) {
    DastButtonSlot.Tap -> Icons.Outlined.TouchApp
    DastButtonSlot.SwipeUp -> Icons.Outlined.SwipeUp
}

private fun DastButtonSlot.nameRes(): Int = when (this) {
    DastButtonSlot.Tap -> R.string.home_quickpick_slot_tap
    DastButtonSlot.SwipeUp -> R.string.home_quickpick_slot_swipe_up
}

@Preview(widthDp = 360, heightDp = 720)
@Composable
private fun DastQuickPickContentPreview() {
    DastLauncherTheme {
        DastQuickPickContent(state = DastButtonState(), onPick = { _, _ -> }, onMoreInSettings = {})
    }
}

@Preview(widthDp = 360, heightDp = 720)
@Composable
private fun DastQuickPickSwipeUpPreview() {
    DastLauncherTheme {
        DastQuickPickContent(
            state = DastButtonState(swipeUp = DastButtonAction.Flashlight, torchOn = true),
            onPick = { _, _ -> },
            onMoreInSettings = {},
            initialSlot = DastButtonSlot.SwipeUp,
        )
    }
}

private const val SLIDE_DIVISOR = 6
