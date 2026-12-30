package dev.sebesta.dastlauncher.feature.settings.iconcoverage

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import dev.sebesta.dastlauncher.core.designsystem.component.Backdrop
import dev.sebesta.dastlauncher.core.designsystem.component.DastLoadingIndicator
import dev.sebesta.dastlauncher.core.designsystem.component.DastSnackbarHost
import dev.sebesta.dastlauncher.core.designsystem.component.EmptyState
import dev.sebesta.dastlauncher.core.designsystem.component.RetainedSheet
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.preview.PreviewSettingsConditions
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewTheme
import dev.sebesta.dastlauncher.feature.settings.ui.settingsCardItems

@Composable
internal fun IconCoverageScreen(
    state: IconCoverageUiState,
    onEvent: (IconCoverageEvent) -> Unit,
    loadImage: IconReplacementLoader,
    modifier: Modifier = Modifier,
) {
    val snackbar = remember { SnackbarHostState() }
    Box(modifier.fillMaxSize()) {
        when {
            !state.isLoaded -> DastLoadingIndicator(
                contentDescription = stringResource(R.string.settings_icon_coverage_loading),
                modifier = Modifier.align(Alignment.Center),
            )

            state.indexUnavailable -> CoverageMessage(
                title = stringResource(R.string.settings_icon_coverage_title),
                message = stringResource(R.string.backup_error_app_list_not_loaded),
                icon = Icons.Outlined.Extension,
            )

            !state.hasUsablePack -> CoverageMessage(
                title = stringResource(R.string.settings_icon_coverage_no_pack_title),
                message = stringResource(R.string.settings_icon_coverage_no_pack_body),
                icon = Icons.Outlined.Extension,
            )

            state.apps.isEmpty() -> CoverageMessage(
                title = stringResource(R.string.settings_icon_coverage_complete_title),
                message = stringResource(R.string.settings_icon_coverage_complete_body),
                icon = Icons.Outlined.CheckCircle,
            )

            else -> UncoveredAppsList(state.apps, onChoose = { onEvent(IconCoverageEvent.AppChosen(it)) })
        }
        DastSnackbarHost(
            hostState = snackbar,
            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding(),
        )
    }
    RetainedSheet(state.picker) { picker ->
        IconReplacementSheet(state = picker, onEvent = onEvent, loadImage = loadImage)
    }
    IconCoverageNoticeEffect(notice = state.notice, host = snackbar, onEvent = onEvent)
}

@Composable
private fun UncoveredAppsList(apps: List<UncoveredApp>, onChoose: (UncoveredApp) -> Unit) {
    val navigationBar = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = Spacing.Large,
            top = Spacing.Small,
            end = Spacing.Large,
            bottom = navigationBar + Spacing.Large,
        ),
        verticalArrangement = Arrangement.spacedBy(Spacing.SegmentedGap),
    ) {
        item(key = INTRO_KEY) {
            Text(
                text = stringResource(R.string.settings_icon_coverage_intro, apps.size),
                modifier = Modifier.padding(start = Spacing.Large, end = Spacing.Large, bottom = Spacing.Medium),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        settingsCardItems(apps, key = { it.key }) { app -> UncoveredAppRow(app, onChoose = { onChoose(app) }) }
    }
}

@Composable
private fun CoverageMessage(title: String, message: String, icon: ImageVector) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center,
    ) {
        EmptyState(
            title = title,
            message = message,
            icon = rememberVectorPainter(icon),
            backdrop = Backdrop.Surface,
        )
    }
}

@Composable
private fun IconCoverageNoticeEffect(
    notice: IconCoverageNotice?,
    host: SnackbarHostState,
    onEvent: (IconCoverageEvent) -> Unit,
) {
    val message = notice?.let { stringResource(R.string.settings_icon_coverage_notice, it.app.label) }
    val undo = stringResource(R.string.settings_icon_coverage_undo)
    val currentOnEvent by rememberUpdatedState(onEvent)
    LaunchedEffect(notice) {
        if (notice != null && message != null) {
            val result = host.showSnackbar(message = message, actionLabel = undo, duration = SnackbarDuration.Long)
            if (result == SnackbarResult.ActionPerformed) currentOnEvent(IconCoverageEvent.UndoRequested(notice))
            currentOnEvent(IconCoverageEvent.NoticeShown)
        }
    }
}

private const val INTRO_KEY = "intro"

@PreviewSettingsConditions
@Composable
private fun IconCoverageScreenPreview() {
    SettingsPreviewTheme {
        IconCoverageScreen(state = IconCoveragePreviewData.filled, onEvent = {}, loadImage = { _, _, _ -> null })
    }
}

@PreviewSettingsConditions
@Composable
private fun IconCoverageCompletePreview() {
    SettingsPreviewTheme {
        IconCoverageScreen(state = IconCoveragePreviewData.complete, onEvent = {}, loadImage = { _, _, _ -> null })
    }
}
