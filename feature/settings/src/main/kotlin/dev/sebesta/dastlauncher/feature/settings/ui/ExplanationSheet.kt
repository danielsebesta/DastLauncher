package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.settings.R

/**
 * The modal sheet a settings explanation opens in (settings spec rules 15-16): calm and scrollable, dismissed by
 * the scrim, a swipe down or Back. [content] draws inside the sheet's scrolling column, so it must not scroll itself.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ExplanationSheet(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = BottomSheetDefaults.ExpandedShape,
        modifier = modifier,
    ) {
        // The sheet scrolls, not each body: a long body (the sideloaded notification access guide at 200 %) would
        // otherwise be cut at the window's bottom. The inset sits inside the scroll, so the last button clears the
        // navigation bar.
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding(),
            content = content,
        )
    }
}

/**
 * The standard explanation body: a heading, what the permission is for, and the two ways out — continue on to the
 * system page or not now (settings spec rules 15-16). Anything richer, like the notification access guide, draws
 * its own content inside [ExplanationSheet] instead.
 */
@Composable
internal fun ExplanationContent(
    title: String,
    body: String,
    continueLabel: String,
    notNowLabel: String,
    onContinue: () -> Unit,
    onNotNow: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.Large, vertical = Spacing.Medium),
        verticalArrangement = Arrangement.spacedBy(Spacing.Medium),
    ) {
        Text(
            text = title,
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.Small, Alignment.End),
        ) {
            TextButton(onClick = onNotNow) { Text(text = notNowLabel) }
            Button(onClick = onContinue) { Text(text = continueLabel) }
        }
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun ExplanationContentPreview() {
    DastLauncherTheme {
        ExplanationContent(
            title = stringResource(R.string.settings_gesture_lock_disclosure_title),
            body = stringResource(R.string.settings_gesture_lock_disclosure_body),
            continueLabel = stringResource(R.string.settings_gesture_lock_disclosure_continue),
            notNowLabel = stringResource(R.string.settings_gesture_lock_disclosure_not_now),
            onContinue = {},
            onNotNow = {},
        )
    }
}
