package dev.sebesta.dastlauncher.feature.settings.iconcoverage

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.sebesta.dastlauncher.core.common.DefaultDispatcher
import dev.sebesta.dastlauncher.core.common.StopSharingAfterLastSubscriber
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.model.AppIndexStatus
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.data.icons.choice.PerAppIconChoiceRepository
import dev.sebesta.dastlauncher.data.icons.coverage.IconPackCoverageSource
import dev.sebesta.dastlauncher.data.icons.coverage.IconReplacementCatalog
import dev.sebesta.dastlauncher.data.icons.coverage.IconReplacementImage
import dev.sebesta.dastlauncher.data.icons.picker.IconPickerItem
import dev.sebesta.dastlauncher.data.icons.resolve.PerAppIconChoice
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
internal class IconCoverageViewModel @Inject constructor(
    private val appIndex: AppIndexRepository,
    coverageSource: IconPackCoverageSource,
    private val catalog: IconReplacementCatalog,
    private val iconChoices: PerAppIconChoiceRepository,
    @DefaultDispatcher private val dispatcher: CoroutineDispatcher,
) : ViewModel() {
    private val notice = MutableStateFlow<IconCoverageNotice?>(null)
    private val picker = MutableStateFlow<IconReplacementPickerState?>(null)
    private val query = MutableStateFlow("")
    private var pickerJob: Job? = null

    private val candidates = appIndex.index
        .filter { it.status != AppIndexStatus.Loading }
        .map { index -> index.takeIf { it.status == AppIndexStatus.Ready }?.entries?.packIconCandidates() }
        .distinctUntilChanged()
    private val listedApps: Flow<List<UncoveredApp>> = candidates.map { it.orEmpty() }

    val uiState: StateFlow<IconCoverageUiState> = combine(
        candidates,
        coverageSource.coverageOf(listedApps.map { apps -> apps.map { it.id } }),
        notice,
        picker,
    ) { available, coverage, shownNotice, openPicker ->
        val apps = available.orEmpty()
        IconCoverageUiState(
            isLoaded = true,
            indexUnavailable = available == null,
            hasUsablePack = coverage.hasUsablePack,
            apps = apps.filter { it.id in coverage.uncovered },
            notice = shownNotice?.takeIf { it.app in apps },
            picker = openPicker?.takeIf { it.app in apps && it.app.id in coverage.uncovered },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(StopSharingAfterLastSubscriber), IconCoverageUiState())

    fun onEvent(event: IconCoverageEvent) {
        when (event) {
            is IconCoverageEvent.AppChosen -> openPicker(event.app)
            is IconCoverageEvent.QueryChanged -> query.value = event.query
            is IconCoverageEvent.ReplacementChosen -> replaceIcon(event.app, event.icon)
            IconCoverageEvent.PickerDismissed -> closePicker()
            is IconCoverageEvent.UndoRequested -> restore(event.notice)
            IconCoverageEvent.NoticeShown -> notice.value = null
        }
    }

    suspend fun loadImage(
        icon: IconPickerItem.PackDrawable,
        sizePx: Int,
        shape: AppIconShape,
    ): IconReplacementImage? = catalog.image(icon, sizePx, shape)

    private fun openPicker(app: UncoveredApp) {
        if (app !in uiState.value.apps || !app.isAvailable()) return
        closePicker()
        picker.value = IconReplacementPickerState(app)
        pickerJob = viewModelScope.launch {
            listedApps.collectLatest { apps ->
                if (app !in apps) {
                    closePicker()
                } else {
                    val listed = apps.map { it.replacementTarget() }
                    val replacements = catalog.replacementsFor(app.replacementTarget(), listed)
                    query.collectLatest { typed ->
                        val sections = withContext(dispatcher) { replacements.sectionsFor(typed) }
                        picker.update { it?.copy(isLoaded = true, query = typed, sections = sections) }
                    }
                }
            }
        }
    }

    private fun closePicker() {
        pickerJob?.cancel()
        picker.value = null
        query.value = ""
    }

    private fun replaceIcon(app: UncoveredApp, icon: IconPickerItem.PackDrawable) {
        val selected = picker.value ?: return
        if (selected.app != app || selected.sections.none { icon in it.icons }) return
        closePicker()
        viewModelScope.launch {
            val previous = iconChoices.choices.first()[app.id] ?: PerAppIconChoice.Automatic
            val choice = icon.toChoice()
            if (app.isAvailable() && app in uiState.value.apps && iconChoices.setChoice(app.id, choice)) {
                notice.value = IconCoverageNotice(app, previous, choice)
            }
        }
    }

    private fun UncoveredApp.isAvailable(): Boolean {
        val current = appIndex.index.value
        return current.status == AppIndexStatus.Ready && current.find(id)?.canMissAPackIcon() == true
    }

    private fun restore(undone: IconCoverageNotice) {
        if (notice.value != undone) return
        viewModelScope.launch {
            val current = iconChoices.choices.first()[undone.app.id]
            if (current != undone.applied || !undone.app.isAvailable()) return@launch
            when (undone.previous) {
                PerAppIconChoice.Automatic -> iconChoices.clearChoice(undone.app.id)
                else -> iconChoices.setChoice(undone.app.id, undone.previous)
            }
        }
    }
}
