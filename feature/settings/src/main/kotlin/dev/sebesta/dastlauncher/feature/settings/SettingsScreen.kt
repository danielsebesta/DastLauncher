package dev.sebesta.dastlauncher.feature.settings

import android.graphics.drawable.Drawable
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import dev.sebesta.dastlauncher.feature.settings.backup.BackupRoute
import dev.sebesta.dastlauncher.feature.settings.preview.PreviewSettingsConditions
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewData
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewTheme
import dev.sebesta.dastlauncher.feature.settings.ui.AboutSettingsPage
import dev.sebesta.dastlauncher.feature.settings.ui.AppearanceSettingsPage
import dev.sebesta.dastlauncher.feature.settings.ui.GesturesSettingsPage
import dev.sebesta.dastlauncher.feature.settings.ui.HomeSettingsPage
import dev.sebesta.dastlauncher.feature.settings.ui.IconPackPickerPage
import dev.sebesta.dastlauncher.feature.settings.ui.SearchSettingsPage
import dev.sebesta.dastlauncher.feature.settings.ui.SettingsHeader
import dev.sebesta.dastlauncher.feature.settings.ui.SettingsRootList

/**
 * Settings on their own opaque surface, in the theme the user chose. Back on a page returns to the root, which is
 * where settings always open (settings spec rule 14). The backup page is the one branch that holds its own view
 * model, because its state machine and pickers are not part of the settings state this screen hoists.
 */
@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    modifier: Modifier = Modifier,
    onLoadIconPackPreview: (suspend (String) -> Drawable?)? = null,
) {
    BackHandler(enabled = state.page != SettingsPage.Root) { onEvent(SettingsEvent.PageClosed) }
    Surface(modifier = modifier.fillMaxSize()) {
        if (state.page == SettingsPage.Root) {
            val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
            Scaffold(
                modifier = Modifier.fillMaxSize().nestedScroll(scrollBehavior.nestedScrollConnection),
                contentWindowInsets = WindowInsets.safeDrawing,
                topBar = {
                    LargeTopAppBar(
                        title = { Text(stringResource(SettingsPage.Root.title())) },
                        windowInsets = TopAppBarDefaults.windowInsets,
                        scrollBehavior = scrollBehavior,
                    )
                },
            ) { contentPadding ->
                SettingsRootList(state, onEvent, Modifier.fillMaxSize().padding(contentPadding))
            }
        } else {
            Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
                SettingsHeader(
                    title = stringResource(state.page.title()),
                    onBack = { onEvent(SettingsEvent.PageClosed) },
                )
                val pageModifier = Modifier.weight(1f)
                when (state.page) {
                    SettingsPage.Root -> Unit

                    SettingsPage.Appearance -> AppearanceSettingsPage(state, onEvent, pageModifier)

                    SettingsPage.IconPacks -> IconPackPickerPage(
                        state = state,
                        onEvent = onEvent,
                        modifier = pageModifier,
                        onLoadPreview = onLoadIconPackPreview,
                    )

                    SettingsPage.Home -> HomeSettingsPage(state, onEvent, pageModifier)

                    SettingsPage.Search -> SearchSettingsPage(state, onEvent, pageModifier)

                    SettingsPage.Gestures -> GesturesSettingsPage(state, onEvent, pageModifier)

                    SettingsPage.Backup -> BackupRoute(viewModel = hiltViewModel(), modifier = pageModifier)

                    SettingsPage.About -> AboutSettingsPage(state, onEvent, pageModifier)
                }
            }
        }
    }
}

@PreviewSettingsConditions
@Composable
private fun SettingsScreenRootPreview() {
    SettingsPreviewTheme { SettingsScreen(state = SettingsPreviewData.root, onEvent = {}) }
}

@PreviewSettingsConditions
@Composable
private fun SettingsScreenAppearancePreview() {
    SettingsPreviewTheme { SettingsScreen(state = SettingsPreviewData.appearance, onEvent = {}) }
}

@PreviewSettingsConditions
@Composable
private fun SettingsScreenIconPacksPreview() {
    SettingsPreviewTheme {
        SettingsScreen(state = SettingsPreviewData.iconPacks, onEvent = {})
    }
}

@PreviewSettingsConditions
@Composable
private fun SettingsScreenHomePreview() {
    SettingsPreviewTheme { SettingsScreen(state = SettingsPreviewData.home, onEvent = {}) }
}

@PreviewSettingsConditions
@Composable
private fun SettingsScreenSearchPreview() {
    SettingsPreviewTheme { SettingsScreen(state = SettingsPreviewData.search, onEvent = {}) }
}

@PreviewSettingsConditions
@Composable
private fun SettingsScreenAboutPreview() {
    SettingsPreviewTheme { SettingsScreen(state = SettingsPreviewData.about, onEvent = {}) }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun SettingsScreenGesturesPreview() {
    SettingsPreviewTheme { SettingsScreen(state = SettingsPreviewData.gestures, onEvent = {}) }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun SettingsScreenLoadingPreview() {
    SettingsPreviewTheme { SettingsScreen(state = SettingsUiState(), onEvent = {}) }
}
