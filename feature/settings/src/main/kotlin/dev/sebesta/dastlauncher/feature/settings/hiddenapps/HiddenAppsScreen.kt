package dev.sebesta.dastlauncher.feature.settings.hiddenapps

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.sebesta.dastlauncher.core.designsystem.component.Backdrop
import dev.sebesta.dastlauncher.core.designsystem.component.DastSnackbarHost
import dev.sebesta.dastlauncher.core.designsystem.component.EmptyState
import dev.sebesta.dastlauncher.core.designsystem.illustration.Illustration
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.preview.PreviewSettingsConditions
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewTheme
import dev.sebesta.dastlauncher.feature.settings.ui.settingsCardItems

@Composable
internal fun HiddenAppsScreen(
    state: HiddenAppsUiState,
    onEvent: (HiddenAppsEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbar = remember { SnackbarHostState() }
    var choosingKey by rememberSaveable { mutableStateOf<String?>(null) }
    Box(modifier.fillMaxSize()) {
        when {
            !state.isLoaded -> Unit

            state.apps.isEmpty() -> NoHiddenApps()

            else -> HiddenAppsList(
                apps = state.apps,
                onChoose = { choosingKey = it.key },
                onUnhide = { onEvent(HiddenAppsEvent.LevelChosen(it, HiddenLevel.Shown)) },
            )
        }
        DastSnackbarHost(hostState = snackbar, modifier = Modifier.align(Alignment.BottomCenter))
    }
    state.apps.firstOrNull { it.key == choosingKey }?.let { item ->
        HiddenLevelDialog(
            item = item,
            onSelect = { level ->
                choosingKey = null
                onEvent(HiddenAppsEvent.LevelChosen(item, level))
            },
            onDismiss = { choosingKey = null },
        )
    }
    HiddenAppsNoticeEffect(notice = state.notice, host = snackbar, onEvent = onEvent)
}

@Composable
private fun HiddenAppsList(
    apps: List<HiddenAppItem>,
    onChoose: (HiddenAppItem) -> Unit,
    onUnhide: (HiddenAppItem) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = Spacing.Large, vertical = Spacing.Small),
        verticalArrangement = Arrangement.spacedBy(Spacing.SegmentedGap),
    ) {
        item(key = INTRO_KEY) {
            Text(
                text = stringResource(R.string.settings_hidden_apps_intro),
                modifier = Modifier.padding(start = Spacing.Large, end = Spacing.Large, bottom = Spacing.Medium),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        settingsCardItems(apps, key = { it.key }) { item ->
            HiddenAppRow(item = item, onChoose = { onChoose(item) }, onUnhide = { onUnhide(item) })
        }
    }
}

@Composable
private fun NoHiddenApps() {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center,
    ) {
        EmptyState(
            title = stringResource(R.string.settings_hidden_apps_empty_title),
            message = stringResource(R.string.settings_hidden_apps_empty_body),
            backdrop = Backdrop.Surface,
            illustration = Illustration.NoHiddenApps,
        )
    }
}

@Composable
private fun HiddenAppsNoticeEffect(
    notice: HiddenAppsNotice?,
    host: SnackbarHostState,
    onEvent: (HiddenAppsEvent) -> Unit,
) {
    val message = notice?.let { noticeMessage(it) }
    val undo = stringResource(R.string.settings_hidden_apps_undo)
    val currentOnEvent by rememberUpdatedState(onEvent)
    LaunchedEffect(notice) {
        if (notice != null && message != null) {
            val result = host.showSnackbar(message = message, actionLabel = undo, duration = SnackbarDuration.Long)
            if (result == SnackbarResult.ActionPerformed) currentOnEvent(HiddenAppsEvent.UndoRequested(notice))
            currentOnEvent(HiddenAppsEvent.NoticeShown)
        }
    }
}

@Composable
private fun noticeMessage(notice: HiddenAppsNotice): String = stringResource(
    when (notice.level) {
        HiddenLevel.Shown -> R.string.settings_hidden_apps_notice_shown
        HiddenLevel.SearchOnly -> R.string.settings_hidden_apps_notice_search_only
        HiddenLevel.Never -> R.string.settings_hidden_apps_notice_never
    },
    notice.item.label,
)

private const val INTRO_KEY = "intro"

@PreviewSettingsConditions
@Composable
private fun HiddenAppsScreenPreview() {
    SettingsPreviewTheme {
        HiddenAppsScreen(state = HiddenAppsPreviewData.filled, onEvent = {})
    }
}

@PreviewSettingsConditions
@Composable
private fun HiddenAppsEmptyPreview() {
    SettingsPreviewTheme {
        HiddenAppsScreen(state = HiddenAppsPreviewData.empty, onEvent = {})
    }
}
