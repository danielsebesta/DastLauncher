package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import dev.sebesta.dastlauncher.core.designsystem.component.RetainedSheet
import dev.sebesta.dastlauncher.core.designsystem.motion.ExpressiveMotion
import dev.sebesta.dastlauncher.core.designsystem.motion.spatialFadeIn
import dev.sebesta.dastlauncher.core.designsystem.motion.spatialFadeOut
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.appSections

private const val HIDDEN_SCALE = 0.8f

@Composable
internal fun BoxScope.ReorderControls(
    state: HomeUiState.Ready,
    contentDirection: LayoutDirection,
    onEvent: (HomeEvent) -> Unit,
) {
    val reordering = state.editingFavourites
    var adding by rememberSaveable(reordering) { mutableStateOf(false) }
    ReorderPills(
        visible = reordering,
        onAdd = { adding = true },
        onDone = { onEvent(HomeEvent.EditFavouritesDismissed) },
    )
    RetainedSheet(visible = reordering && adding) {
        InDirection(contentDirection) {
            AppPickerSheet(
                title = stringResource(R.string.home_add_favourites_title),
                sections = remember(state.sections) { state.sections.appSections() },
                chosen = remember(state.favourites) { state.favourites.rowIds() },
                onToggle = { app, chosen ->
                    onEvent(if (chosen) HomeEvent.AddFavourite(app) else HomeEvent.UntickFavourite(app))
                },
                onDismiss = { adding = false },
            )
        }
    }
}

@Composable
private fun BoxScope.ReorderPills(visible: Boolean, onAdd: () -> Unit, onDone: () -> Unit) {
    ExpressiveMotion {
        val effects = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
        val spatial = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
        AnimatedVisibility(
            visible = visible,
            enter = spatialFadeIn(effects, spatial, initialScale = HIDDEN_SCALE),
            exit = spatialFadeOut(effects, spatial, targetScale = HIDDEN_SCALE),
            modifier = Modifier.align(Alignment.BottomCenter).safeDrawingPadding(),
            label = "reorder controls",
        ) {
            FlowRow(
                modifier = Modifier.padding(
                    start = Spacing.Large,
                    end = Spacing.Large,
                    bottom = HomeTokens.ActionButtonBottomMargin,
                ),
                horizontalArrangement = Arrangement.spacedBy(Spacing.Small, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(Spacing.Small),
            ) {
                FilledTonalButton(
                    onClick = onAdd,
                    shape = CircleShape,
                    contentPadding = ButtonDefaults.ButtonWithIconContentPadding,
                    modifier = Modifier.heightIn(min = HomeTokens.ActionButtonSize).testTag(HomeTestTags.REORDER_ADD),
                ) {
                    PillContent(Icons.Filled.Add, stringResource(R.string.home_edit_favourites_add))
                }
                Button(
                    onClick = onDone,
                    shape = CircleShape,
                    contentPadding = ButtonDefaults.ButtonWithIconContentPadding,
                    modifier = Modifier.heightIn(min = HomeTokens.ActionButtonSize).testTag(HomeTestTags.REORDER_DONE),
                ) {
                    PillContent(Icons.Filled.Check, stringResource(R.string.home_edit_favourites_done))
                }
            }
        }
    }
}

@Composable
private fun RowScope.PillContent(icon: ImageVector, label: String) {
    Icon(icon, contentDescription = null, Modifier.size(ButtonDefaults.IconSize))
    Text(
        text = label,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(start = ButtonDefaults.IconSpacing),
    )
}

@Preview(widthDp = 360, heightDp = 160)
@Composable
private fun ReorderPillsPreview() {
    DastLauncherTheme {
        Box {
            ReorderPills(visible = true, onAdd = {}, onDone = {})
        }
    }
}
