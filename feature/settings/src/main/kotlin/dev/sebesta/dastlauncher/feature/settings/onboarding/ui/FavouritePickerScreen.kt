package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.Backdrop
import dev.sebesta.dastlauncher.core.designsystem.component.EmptyState
import dev.sebesta.dastlauncher.core.designsystem.component.FilledSearchFieldDefaults
import dev.sebesta.dastlauncher.core.designsystem.motion.AnimatedStateContent
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.icons.AppIcon
import dev.sebesta.dastlauncher.feature.settings.R

/**
 * The first run's favourites picker (onboarding spec rule 7): a search field, then the suggestions as their own
 * ticked section, then one tickable row per app the phone has in lettered sections, a running count and one Done
 * button. The suggested rows start ticked; the user can untick them where they stand.
 *
 * A row is one toggleable target: the whole row ticks, TalkBack reads it as a checkbox with its state, and the row
 * keeps its place in the list while it is ticked.
 */
@Composable
internal fun FavouritePickerScreen(
    state: FavouritePickerState,
    onEvent: (FavouritePickerEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.safeDrawingPadding().padding(horizontal = Spacing.Large, vertical = Spacing.ExtraLarge),
            verticalArrangement = Arrangement.spacedBy(Spacing.Medium),
        ) {
            Text(
                text = stringResource(R.string.onboarding_picker_title),
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                text = stringResource(R.string.onboarding_picker_message),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = pluralStringResource(
                    R.plurals.onboarding_picker_selected,
                    state.selectedCount,
                    state.selectedCount,
                ),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            TextField(
                value = state.query,
                onValueChange = { onEvent(FavouritePickerEvent.QueryChanged(it)) },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(stringResource(R.string.onboarding_picker_search)) },
                leadingIcon = { Icon(imageVector = Icons.Outlined.Search, contentDescription = null) },
                singleLine = true,
                shape = FilledSearchFieldDefaults.shape,
                colors = FilledSearchFieldDefaults.colors(),
            )
            PickerList(state, onEvent, Modifier.weight(1f))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.Small, Alignment.End),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(
                    onClick = { onEvent(FavouritePickerEvent.CancelRequested) },
                    modifier = Modifier.heightIn(min = Sizes.MinTouchTarget),
                ) {
                    Text(stringResource(R.string.onboarding_picker_back))
                }
                Button(
                    onClick = { onEvent(FavouritePickerEvent.Confirmed) },
                    modifier = Modifier.heightIn(min = Sizes.MinTouchTarget),
                ) {
                    Text(stringResource(R.string.onboarding_picker_done))
                }
            }
        }
    }
}

private enum class PickerPhase {
    Loading,
    Empty,
    Content,
}

private fun FavouritePickerState.phase(): PickerPhase = when {
    isLoading -> PickerPhase.Loading
    rows.isEmpty() && suggestions.isEmpty() -> PickerPhase.Empty
    else -> PickerPhase.Content
}

@Composable
private fun PickerList(
    state: FavouritePickerState,
    onEvent: (FavouritePickerEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    AnimatedStateContent(
        state = state,
        key = { it.phase() },
        transitionSpec = { fadeIn(effects) togetherWith fadeOut(effects) },
        modifier = modifier,
        label = "favourite picker list",
    ) { phase, shownState ->
        when (phase) {
            PickerPhase.Loading -> CenteredMessage(
                stringResource(R.string.onboarding_picker_loading),
                Modifier.fillMaxSize(),
            )

            PickerPhase.Empty -> EmptyState(
                title = stringResource(R.string.onboarding_picker_no_match),
                modifier = Modifier.fillMaxSize(),
                backdrop = Backdrop.Surface,
            )

            PickerPhase.Content -> LazyColumn(modifier = Modifier.fillMaxSize()) {
                if (shownState.suggestions.isNotEmpty()) {
                    item(key = "section-suggestions") {
                        SectionHeading(stringResource(R.string.onboarding_picker_suggestions))
                    }
                    items(
                        shownState.suggestions,
                        key = { row -> "suggestion-${rowKey(row)}" },
                    ) { row ->
                        PickerRow(row, onToggle = { onEvent(FavouritePickerEvent.Toggled(row.id)) })
                    }
                }
                shownState.sections.forEach { section ->
                    item(key = "section-${section.label}") {
                        SectionHeading(section.label)
                    }
                    items(
                        section.rows,
                        key = { row -> "app-${rowKey(row)}" },
                    ) { row ->
                        PickerRow(row, onToggle = { onEvent(FavouritePickerEvent.Toggled(row.id)) })
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeading(label: String) {
    Text(
        text = label,
        modifier = Modifier.semantics { heading() }.padding(vertical = Spacing.Small),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

private fun rowKey(row: FavouritePickerRow): String =
    "${row.id.packageName}/${row.id.activityName}/${row.id.profileSerial}"

@Composable
private fun CenteredMessage(text: String, modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth().padding(Spacing.ExtraLarge), horizontalArrangement = Arrangement.Center) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun PickerRow(row: FavouritePickerRow, onToggle: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = Sizes.AppRowMinHeight)
            .toggleable(value = row.isSelected, role = Role.Checkbox, onValueChange = { onToggle() })
            .padding(horizontal = Spacing.ExtraSmall, vertical = Spacing.Small),
        horizontalArrangement = Arrangement.spacedBy(Spacing.Medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppIcon(id = row.id, label = row.label, size = Sizes.AppIconSmall)
        Text(
            text = row.label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyLarge,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        // The row is the target, so the box only shows the state.
        Checkbox(checked = row.isSelected, onCheckedChange = null)
    }
}

private val PreviewPickerState = FavouritePickerState(
    suggestions = listOf(
        FavouritePickerRow(previewId("messaging"), "Messages", isSelected = true),
        FavouritePickerRow(previewId("dialer"), "Phone", isSelected = true),
    ),
    sections = listOf(
        FavouritePickerSection(
            "C",
            listOf(FavouritePickerRow(previewId("camera"), "Camera", isSelected = false)),
        ),
        FavouritePickerSection(
            "M",
            listOf(
                FavouritePickerRow(previewId("maps"), "Maps", isSelected = false),
                FavouritePickerRow(previewId("messaging"), "Messages", isSelected = true),
            ),
        ),
        FavouritePickerSection(
            "P",
            listOf(FavouritePickerRow(previewId("dialer"), "Phone", isSelected = true)),
        ),
    ),
    selectedCount = 2,
    isLoading = false,
)

private fun previewId(packageName: String) = AppEntryId(
    packageName = "com.example.$packageName",
    activityName = "com.example.$packageName.Main",
    profileSerial = 0,
)

@Preview(widthDp = 360, heightDp = 720)
@Composable
private fun FavouritePickerScreenPreview() {
    DastLauncherTheme { FavouritePickerScreen(PreviewPickerState, onEvent = {}) }
}

@Preview(widthDp = 360, heightDp = 720)
@Composable
private fun FavouritePickerScreenLoadingPreview() {
    DastLauncherTheme { FavouritePickerScreen(FavouritePickerState(), onEvent = {}) }
}

@Preview(widthDp = 360, heightDp = 720)
@Composable
private fun FavouritePickerScreenNoMatchPreview() {
    DastLauncherTheme {
        FavouritePickerScreen(PreviewPickerState.copy(sections = emptyList(), query = "zz"), onEvent = {})
    }
}
