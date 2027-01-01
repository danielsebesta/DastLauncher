package dev.sebesta.dastlauncher.feature.settings.modes

import android.nfc.NfcAdapter
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting

@Composable
internal fun ModesRoute(
    modifier: Modifier = Modifier,
    highlight: SearchableSetting? = null,
    viewModel: ModesViewModel = hiltViewModel(),
    appsOf: @Composable () -> List<ModeAppOption> = { modeApps() },
) {
    val context = LocalContext.current
    val nfcAvailable = remember(context) { NfcAdapter.getDefaultAdapter(context) != null }
    val state = viewModel.state.collectAsStateWithLifecycle().value.copy(nfcAvailable = nfcAvailable)
    val apps = appsOf()
    var draft by rememberSaveable(stateSaver = LauncherModeSaver) { mutableStateOf(null) }
    var picking by rememberSaveable { mutableStateOf<ModeAppList?>(null) }
    var bindingTag by rememberSaveable { mutableStateOf(false) }
    fun edit(change: (LauncherMode) -> LauncherMode) {
        draft = draft?.let { ModesNavigation.sanitiseDraft(change(it)) }
    }
    LaunchedEffect(highlight, state.isLoaded) {
        ModesNavigation.modeToOpenFor(highlight, state, editing = draft != null)?.let { draft = it }
    }
    ModesSettingsPage(
        state = state,
        draft = draft,
        onDraftChange = { draft = it },
        onAutomatic = { viewModel.chooseMode(null) },
        onPinMode = viewModel::chooseMode,
        onSaveMode = viewModel::saveMode,
        onDeleteMode = viewModel::deleteMode,
        onPickFavourites = { picking = ModeAppList.Favourites },
        onPickHide = { picking = ModeAppList.Hidden },
        onBindTag = { bindingTag = true },
        modifier = modifier,
        highlight = highlight,
        distracting = remember(apps) { DistractingApps.hiddenAtStartFrom(apps) },
    )
    viewModel.leavingMode.collectAsStateWithLifecycle().value?.let { leaving ->
        LeavingModePause(leaving = leaving, onLeave = viewModel::leaveMode, onStay = viewModel::stayInMode)
    }
    val editing = draft ?: return
    picking?.let { list ->
        ModeAppsSheet(
            title = stringResource(list.title),
            apps = apps,
            suggested = remember(apps, list) { list.suggestedFrom(apps) },
            chosen = list.of(editing),
            onToggle = { app, chosen -> edit { list.toggled(it, app, chosen) } },
            onDismiss = { picking = null },
        )
    }
    if (bindingTag) {
        BindTagDialog(
            onBind = { tagId ->
                bindingTag = false
                edit { it.copy(nfcTagId = tagId) }
            },
            onDismiss = { bindingTag = false },
        )
    }
}

@Composable
private fun modeApps(viewModel: ModeAppsViewModel = hiltViewModel()): List<ModeAppOption> =
    viewModel.apps.collectAsStateWithLifecycle().value
