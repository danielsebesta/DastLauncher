package dev.sebesta.dastlauncher.feature.settings.hiddenapps

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.sebesta.dastlauncher.core.model.AppIndexStatus
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.data.apps.storedLevel
import dev.sebesta.dastlauncher.data.library.LibraryStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
internal class HiddenAppsViewModel @Inject constructor(
    appIndex: AppIndexRepository,
    private val library: LibraryStore,
) : ViewModel() {
    private val notice = MutableStateFlow<HiddenAppsNotice?>(null)

    val uiState: StateFlow<HiddenAppsUiState> = combine(appIndex.index, notice) { index, shown ->
        HiddenAppsUiState(
            isLoaded = index.status != AppIndexStatus.Loading,
            apps = index.entries.hiddenAppItems(),
            notice = shown,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), HiddenAppsUiState())

    fun onEvent(event: HiddenAppsEvent) {
        when (event) {
            is HiddenAppsEvent.LevelChosen -> change(event.item, event.level, announce = true)

            is HiddenAppsEvent.UndoRequested -> with(event.notice) {
                change(item.copy(level = level), item.level, announce = false)
            }

            HiddenAppsEvent.NoticeShown -> notice.value = null
        }
    }

    private fun change(item: HiddenAppItem, level: HiddenLevel, announce: Boolean) {
        if (item.level == level) return
        viewModelScope.launch {
            val written = library.setHiddenLevel(item.libraryKey(), level.storedLevel())
            if (written && announce) notice.value = HiddenAppsNotice(item, level)
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MS: Long = 5_000L
    }
}
