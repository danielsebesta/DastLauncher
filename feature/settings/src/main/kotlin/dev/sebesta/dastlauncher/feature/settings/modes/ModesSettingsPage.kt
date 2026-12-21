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
                canDelete = state.modes.any { it.id == current.id },
            )
        },
    )
}
