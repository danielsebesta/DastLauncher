package dev.sebesta.dastlauncher.feature.widgets.ui

import android.appwidget.AppWidgetProviderInfo
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.DastBottomSheet
import dev.sebesta.dastlauncher.core.designsystem.component.SegmentedCardGroup
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.data.widgets.WidgetProfileKind
import dev.sebesta.dastlauncher.data.widgets.WidgetProviderIdentity
import dev.sebesta.dastlauncher.data.widgets.WidgetSurface
import dev.sebesta.dastlauncher.feature.widgets.R
import dev.sebesta.dastlauncher.feature.widgets.StackEditorState
import dev.sebesta.dastlauncher.feature.widgets.WidgetsEvent
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacement

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun StackEditorSheet(
    state: StackEditorState,
    infoFor: (WidgetPlacement) -> AppWidgetProviderInfo?,
    onEvent: (WidgetsEvent) -> Unit,
) {
    DastBottomSheet(
        onDismissRequest = { onEvent(WidgetsEvent.StackEditorClosed) },
        sheetState = rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
        ),
    ) {
        StackEditorContent(state = state, infoFor = infoFor, onEvent = onEvent)
    }
}

@Composable
internal fun StackEditorContent(
    state: StackEditorState,
    infoFor: (WidgetPlacement) -> AppWidgetProviderInfo?,
    onEvent: (WidgetsEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = Spacing.Large, vertical = Spacing.Medium),
        verticalArrangement = Arrangement.spacedBy(Spacing.Medium),
    ) {
        Text(
            text = stringResource(R.string.widgets_stack_title),
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            text = stringResource(R.string.widgets_stack_summary),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        SegmentedCardGroup {
            state.pages.forEachIndexed { index, page ->
                item {
                    StackPageRow(
                        page = page,
                        info = infoFor(page),
                        position = index,
                        count = state.pages.size,
                        onEvent = onEvent,
                    )
                }
            }
        }
        if (state.hasRoom && state.others.isNotEmpty()) {
            Text(
                text = stringResource(R.string.widgets_stack_others),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.semantics { heading() },
            )
            SegmentedCardGroup {
                state.others.forEach { widget ->
                    item {
                        JoinStackRow(
                            widget = widget,
                            info = infoFor(widget),
                            onJoin = { onEvent(WidgetsEvent.StackPageAdded(widget.uuid)) },
                        )
                    }
                }
            }
        }
        Button(
            onClick = { onEvent(WidgetsEvent.StackWidgetPickerOpened) },
            enabled = state.hasRoom,
            modifier = Modifier.fillMaxWidth(),
        ) { Text(text = stringResource(R.string.widgets_stack_add_new)) }
    }
}

@Preview(widthDp = 360, heightDp = 720)
@Composable
private fun StackEditorContentPreview() {
    fun widget(name: String) = WidgetPlacement(
        uuid = name,
        appWidgetId = null,
        provider = WidgetProviderIdentity("dev.example", name),
        profileKind = WidgetProfileKind.Personal,
        profileSerial = null,
        surface = WidgetSurface.HomeInline,
        heightDp = 0,
        savedLabel = name,
        isPendingConfig = false,
    )
    DastLauncherTheme {
        StackEditorContent(
            state = StackEditorState(listOf(widget("Weather"), widget("Agenda")), listOf(widget("Clock"))),
            infoFor = { null },
            onEvent = {},
        )
    }
}
