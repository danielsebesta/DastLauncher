package dev.sebesta.dastlauncher.feature.settings.modes

import android.nfc.NfcAdapter
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting

/*
 * Modes with its view model: the entry SettingsSubPage shows for SettingsPage.Modes, in the same
 * shape as BackupRoute. The host draws the header; this owns state collection and the writes
 * (Automatic clears the pin, pin/save/delete go through the view model and its codec boundary).
 *
 * Picker gap, stated plainly: the four picker callbacks default to doing nothing because no app
 * picker, wallpaper picker or NFC bind sheet is wired to the editor yet. The editor rows for
 * favourites, hidden apps, wallpaper and tag therefore open nothing until the host passes real
 * pickers (multi-select app picker with Private Space absent and work badged, system wallpaper
 * picker, NFC bind sheet), each returning the updated draft through the result callback. Name,
 * schedule, pin, save and delete work without them. Nothing here fakes a pick: a row that does
 * nothing is a known gap, a row that silently stores a wrong choice would be a bug.
 *
 * Motion and access live in ModesSettingsPage/ModesSettingsScreen: standard-scheme springs,
 * nothing linear, reduced motion snaps, rows are single TalkBack stops with state in the label,
 * summaries wrap at 200% font, start/end padding only so RTL needs no mirror.
 */
@Composable
internal fun ModesRoute(
    modifier: Modifier = Modifier,
    highlight: SearchableSetting? = null,
    onPickFavourites: (LauncherMode, (LauncherMode) -> Unit) -> Unit = { _, _ -> },
    onPickHide: (LauncherMode, (LauncherMode) -> Unit) -> Unit = { _, _ -> },
    onChooseWallpaper: (LauncherMode, (LauncherMode) -> Unit) -> Unit = { _, _ -> },
    onBindTag: (LauncherMode, (LauncherMode) -> Unit) -> Unit = { _, _ -> },
    viewModel: ModesViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    // Platform capability, read once: without NFC the editor hides the tag row rather than
    // offering a dead one. Same check as feature/home's nfcAvailable, kept local so settings
    // does not depend on the home feature for one adapter lookup.
    viewModel.nfcAvailable = remember(context) { NfcAdapter.getDefaultAdapter(context) != null }
    val state = viewModel.state.collectAsStateWithLifecycle().value
    ModesSettingsPage(
        state = state,
        onAutomatic = { viewModel.setManualMode(null) },
        onPinMode = viewModel::setManualMode,
        onSaveMode = viewModel::saveMode,
        onDeleteMode = viewModel::deleteMode,
        onPickFavourites = onPickFavourites,
        onPickHide = onPickHide,
        onChooseWallpaper = onChooseWallpaper,
        onBindTag = onBindTag,
        modifier = modifier,
        highlight = highlight,
    )
}
