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
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting

@Composable
internal fun ModesRoute(
    modifier: Modifier = Modifier,
    highlight: SearchableSetting? = null,
    onPickFavourites: (LauncherMode, (LauncherMode) -> Unit) -> Unit = { _, _ -> },
    onPickHide: (LauncherMode, (LauncherMode) -> Unit) -> Unit = { _, _ -> },
    onChooseWallpaper: (LauncherMode, (LauncherMode) -> Unit) -> Unit = { _, _ -> },
    viewModel: ModesViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    LaunchedEffect(viewModel, context) {
        viewModel.setNfcAvailable(NfcAdapter.getDefaultAdapter(context) != null)
    }
    val state = viewModel.state.collectAsStateWithLifecycle().value
    var bindTag by remember { mutableStateOf<((String) -> Unit)?>(null) }
    ModesSettingsPage(
        state = state,
        onAutomatic = { viewModel.setManualMode(null) },
        onPinMode = viewModel::setManualMode,
        onSaveMode = viewModel::saveMode,
        onDeleteMode = viewModel::deleteMode,
        onPickFavourites = onPickFavourites,
        onPickHide = onPickHide,
        onChooseWallpaper = onChooseWallpaper,
        onBindTag = { mode, onBound -> bindTag = { tagId -> onBound(mode.copy(nfcTagId = tagId)) } },
        modifier = modifier,
        highlight = highlight,
    )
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
