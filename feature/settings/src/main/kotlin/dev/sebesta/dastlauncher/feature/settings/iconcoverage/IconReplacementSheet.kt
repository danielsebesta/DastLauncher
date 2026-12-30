package dev.sebesta.dastlauncher.feature.settings.iconcoverage

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import dev.sebesta.dastlauncher.core.designsystem.component.Backdrop
import dev.sebesta.dastlauncher.core.designsystem.component.DastBottomSheet
import dev.sebesta.dastlauncher.core.designsystem.component.DastLoadingIndicator
import dev.sebesta.dastlauncher.core.designsystem.component.EmptyState
import dev.sebesta.dastlauncher.core.designsystem.component.FilledSearchFieldDefaults
import dev.sebesta.dastlauncher.core.designsystem.component.SheetTitle
import dev.sebesta.dastlauncher.core.designsystem.illustration.Illustration
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.preview.PreviewSettingsConditions
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun IconReplacementSheet(
    state: IconReplacementPickerState,
    onEvent: (IconCoverageEvent) -> Unit,
    loadImage: IconReplacementLoader,
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    DastBottomSheet(
        onDismissRequest = { onEvent(IconCoverageEvent.PickerDismissed) },
        sheetState = sheetState,
    ) {
        IconReplacementContent(state = state, onEvent = onEvent, loadImage = loadImage)
    }
}

@Composable
internal fun IconReplacementContent(
    state: IconReplacementPickerState,
    onEvent: (IconCoverageEvent) -> Unit,
    loadImage: IconReplacementLoader,
    modifier: Modifier = Modifier,
) {
    val query = rememberTextFieldState(state.query)
    val currentOnEvent by rememberUpdatedState(onEvent)
    LaunchedEffect(query) {
        snapshotFlow { query.text.toString() }.collect { currentOnEvent(IconCoverageEvent.QueryChanged(it)) }
    }
    Column(modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(Spacing.Medium)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.Large),
            horizontalArrangement = Arrangement.spacedBy(Spacing.Medium),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            UncoveredAppIcon(state.app)
            SheetTitle(
                text = stringResource(R.string.settings_icon_coverage_picker_title, state.app.label),
                modifier = Modifier.weight(1f),
            )
        }
        ReplacementSearchField(query)
        Box(Modifier.fillMaxWidth().weight(1f)) {
            when {
                !state.isLoaded -> DastLoadingIndicator(
                    contentDescription = stringResource(R.string.settings_icon_coverage_loading),
                    modifier = Modifier.align(Alignment.Center),
                )

                state.sections.isEmpty() -> NoReplacements(state.query)

                else -> IconReplacementGrid(
                    sections = state.sections,
                    onChoose = { onEvent(IconCoverageEvent.ReplacementChosen(state.app, it)) },
                    loadImage = loadImage,
                )
            }
        }
    }
}

@Composable
private fun ReplacementSearchField(query: TextFieldState) {
    val keyboard = LocalSoftwareKeyboardController.current
    TextField(
        state = query,
        modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.Large),
        placeholder = { Text(stringResource(R.string.settings_icon_coverage_search_hint)) },
        leadingIcon = { Icon(imageVector = Icons.Outlined.Search, contentDescription = null) },
        trailingIcon = if (query.text.isEmpty()) {
            null
        } else {
            {
                IconButton(onClick = { query.clearText() }) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = stringResource(R.string.settings_search_clear),
                    )
                }
            }
        },
        lineLimits = TextFieldLineLimits.SingleLine,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        onKeyboardAction = { keyboard?.hide() },
        shape = FilledSearchFieldDefaults.shape,
        colors = FilledSearchFieldDefaults.colors(),
    )
}

@Composable
private fun NoReplacements(query: String) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        EmptyState(
            title = stringResource(R.string.settings_icon_coverage_no_match),
            message = query.ifBlank { null },
            backdrop = Backdrop.Surface,
            illustration = Illustration.NothingFound,
            announce = true,
        )
    }
}

@PreviewSettingsConditions
@Composable
private fun IconReplacementContentPreview() {
    SettingsPreviewTheme {
        IconReplacementContent(
            state = IconCoveragePreviewData.picker,
            onEvent = {},
            loadImage = { _, _, _ -> null },
        )
    }
}
