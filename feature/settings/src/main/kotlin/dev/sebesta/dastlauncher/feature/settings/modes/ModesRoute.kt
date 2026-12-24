package dev.sebesta.dastlauncher.feature.settings.modes

import android.nfc.NfcAdapter
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
    LaunchedEffect(viewModel, context) {
        viewModel.setNfcAvailable(NfcAdapter.getDefaultAdapter(context) != null)
    }
    val state = viewModel.state.collectAsStateWithLifecycle().value
    var picking by remember { mutableStateOf<ModeAppsPicking?>(null) }
    val pickWallpaper = rememberWallpaperPicker()
    var bindTag by remember { mutableStateOf<((String) -> Unit)?>(null) }
    ModesSettingsPage(
        state = state,
        onAutomatic = { viewModel.setManualMode(null) },
        onPinMode = viewModel::setManualMode,
        onSaveMode = viewModel::saveMode,
        onDeleteMode = viewModel::deleteMode,
        onPickFavourites = { mode, onPicked -> picking = ModeAppsPicking(ModeAppList.Favourites, mode, onPicked) },
        onPickHide = { mode, onPicked -> picking = ModeAppsPicking(ModeAppList.Hidden, mode, onPicked) },
        onChooseWallpaper = { mode, onChosen -> pickWallpaper { onChosen(mode.copy(wallpaperRef = it)) } },
        onBindTag = { mode, onBound -> bindTag = { tagId -> onBound(mode.copy(nfcTagId = tagId)) } },
        modifier = modifier,
        highlight = highlight,
    )
    picking?.let { current ->
        ModeAppsSheet(
            title = stringResource(current.list.title),
            apps = appsOf(),
            chosen = current.list.of(current.mode),
            onToggle = { app, chosen ->
                val mode = current.list.toggled(current.mode, app, chosen)
                picking = current.next(mode)
                current.onPicked(mode)
            },
            onDismiss = { picking = null },
        )
    }
    bindTag?.let { bind ->
        BindTagDialog(
            onBind = { tagId ->
                bindTag = null
                bind(tagId)
            },
            onDismiss = { bindTag = null },
        )
    }
}

@Composable
private fun modeApps(viewModel: ModeAppsViewModel = hiltViewModel()): List<ModeAppOption> =
    viewModel.apps.collectAsStateWithLifecycle().value
