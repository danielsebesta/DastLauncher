package dev.sebesta.dastlauncher.feature.settings.modes

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.ModeEntry
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting
import java.util.UUID

@Composable
internal fun ModesSettingsPage(
    state: ModesUiState,
    draft: LauncherMode?,
    onDraftChange: (LauncherMode?) -> Unit,
    onAutomatic: () -> Unit,
    onPinMode: (String) -> Unit,
    onSaveMode: (LauncherMode) -> Unit,
    onDeleteMode: (String) -> Unit,
    onPickFavourites: () -> Unit,
    onPickHide: () -> Unit,
    onBindTag: () -> Unit,
    modifier: Modifier = Modifier,
    highlight: SearchableSetting? = null,
    distracting: List<ModeEntry> = emptyList(),
) {
    val shownHighlight = ModesNavigation.highlightFor(
        entry = highlight,
        hasModes = state.modes.isNotEmpty(),
        editing = draft != null,
    )
    BackHandler(enabled = draft != null) { onDraftChange(null) }

    ModesAnimatedContent(
        editing = draft,
        list = {
            ModesSettingsContent(
                state = state,
                onAutomatic = onAutomatic,
                onPinMode = onPinMode,
                onAddMode = {
                    if (state.canAddMode) {
                        onDraftChange(LauncherMode(id = UUID.randomUUID().toString(), name = ""))
                    }
                },
                onEditMode = onDraftChange,
                modifier = modifier,
                highlight = shownHighlight,
                distracting = distracting,
            )
        },
        editor = { initial ->
            val current = draft?.takeIf { it.id == initial.id } ?: initial
            ModeEditorContent(
                draft = current,
                onDraftChange = onDraftChange,
                activeModeId = state.active.mode?.id,
                nfcAvailable = state.nfcAvailable,
                onPickFavourites = onPickFavourites,
                onPickHide = onPickHide,
                onBindTag = onBindTag,
                onSave = { saved ->
                    onSaveMode(saved)
                    onDraftChange(null)
                },
                onDelete = { deleted ->
                    onDeleteMode(deleted.id)
                    onDraftChange(null)
                },
                modifier = modifier,
                highlight = shownHighlight,
                canDelete = state.modes.any { it.id == current.id },
            )
        },
    )
}
