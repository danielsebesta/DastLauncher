package dev.sebesta.dastlauncher.feature.settings.modes

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting
import java.util.UUID

/*
 * The Modes page body (SettingsPage.Modes, registered after Home; the host
 * draws the page header and the root row, as for the other pages). This body
 * owns only list-versus-editor navigation: Back in the editor returns to the
 * list, Back on the list is the host's (settings root). The list/editor swap
 * is ModesAnimatedContent — standard-scheme spatial spring plus effects
 * fade, reduced motion snaps through the scheme, nothing linear, and the
 * vertical slide needs no RTL mirror.
 *
 * State and writes come from ModesViewModel through the host, like
 * BackupScreen's state and events: [onAutomatic] clears the pin, [onPinMode]
 * pins until Automatic (D10), [onSaveMode]/[onDeleteMode] write through the
 * codec boundary. App, wallpaper and tag picking are the host's existing
 * surfaces; each receives the draft and a result callback, so what the user
 * picked lands back in the editor and nothing is stored until Save. The app
 * picker must not offer Private Space entries and must badge work entries,
 * as elsewhere; ModesNavigation.sanitiseDraft drops a private entry again
 * if one ever arrives (fail-closed).
 *
 * A search result opens this page with [highlight]; the plate is resolved by
 * ModesNavigation.highlightFor so it never names a row that is not shown.
 * It stays while the page is open (the host clears it on leaving, as the
 * settings view model does on PageClosed) rather than flashing for a frame.
 * TalkBack reads
 * each row as one stop with its state in the label (see the screen file);
 * summaries wrap at 200% font and no row has a fixed height.
 */
@Composable
internal fun ModesSettingsPage(
    state: ModesUiState,
    onAutomatic: () -> Unit,
    onPinMode: (String) -> Unit,
    onSaveMode: (LauncherMode) -> Unit,
    onDeleteMode: (String) -> Unit,
    onPickFavourites: (LauncherMode, (LauncherMode) -> Unit) -> Unit,
    onPickHide: (LauncherMode, (LauncherMode) -> Unit) -> Unit,
    onChooseWallpaper: (LauncherMode, (LauncherMode) -> Unit) -> Unit,
    onBindTag: (LauncherMode, (LauncherMode) -> Unit) -> Unit,
    modifier: Modifier = Modifier,
    highlight: SearchableSetting? = null,
) {
    // The draft being edited, or null on the list. Not saveable: process death returns to the
    // list with nothing stored, which is the same promise as leaving without Save.
    var draft by remember { mutableStateOf<LauncherMode?>(null) }
    val editing = draft
    val shownHighlight = ModesNavigation.highlightFor(
        entry = highlight,
        hasModes = state.modes.isNotEmpty(),
        editing = editing != null,
    )
    BackHandler(enabled = editing != null) { draft = null }

    ModesAnimatedContent(
        editing = editing,
        list = {
            ModesSettingsContent(
                state = state,
                onAutomatic = onAutomatic,
                onPinMode = onPinMode,
                onAddMode = {
                    // At the 16-mode cap the row is disabled with its reason; this is the
                    // second gate so a stale state cannot open a seventeenth editor.
                    if (state.canAddMode) {
                        draft = LauncherMode(id = UUID.randomUUID().toString(), name = "")
                    }
                },
                onEditMode = { mode -> draft = mode },
                modifier = modifier,
                highlight = shownHighlight,
            )
        },
        editor = { initial ->
            // Keyed by the mode id inside the animated content: switching drafts cannot carry
            // one mode's edits into another.
            val current = draft?.takeIf { it.id == initial.id } ?: initial
            ModeEditorContent(
                draft = current,
                onDraftChange = { next -> draft = next },
                activeModeId = state.active.mode?.id,
                nfcAvailable = state.nfcAvailable,
                onPickFavourites = { picked -> onPickFavourites(picked) { draft = ModesNavigation.sanitiseDraft(it) } },
                onPickHide = { picked -> onPickHide(picked) { draft = ModesNavigation.sanitiseDraft(it) } },
                onChooseWallpaper = { picked ->
                    onChooseWallpaper(picked) { draft = ModesNavigation.sanitiseDraft(it) }
                },
                onBindTag = { picked -> onBindTag(picked) { draft = ModesNavigation.sanitiseDraft(it) } },
                onSave = { saved ->
                    onSaveMode(saved)
                    draft = null
                },
                onDelete = { deleted ->
                    onDeleteMode(deleted.id)
                    draft = null
                },
                modifier = modifier,
                highlight = shownHighlight,
            )
        },
    )
}
