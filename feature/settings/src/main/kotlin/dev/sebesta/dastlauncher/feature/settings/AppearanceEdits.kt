package dev.sebesta.dastlauncher.feature.settings

import dev.sebesta.dastlauncher.data.settings.AppearanceSettings
import dev.sebesta.dastlauncher.data.settings.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal class AppearanceEdits(
    private val settings: SettingsRepository,
    private val packs: GlobalIconPackSettings,
) {
    private val mutex = Mutex()
    private val history = MutableStateFlow<Edit?>(null)
    val last = history.asStateFlow()

    suspend fun change(page: SettingsPage, save: suspend SettingsRepository.() -> Unit) = mutex.withLock {
        val before = snapshot()
        settings.save()
        val after = snapshot()
        if (before != after) history.value = Edit(page, before, after)
    }

    suspend fun undo() = mutex.withLock {
        val edit = history.value ?: return@withLock
        history.value = null
        if (edit.after != snapshot()) return@withLock
        val previous = edit.before
        if (previous.packages != edit.after.packages) packs.selectAll(previous.packages)
        restore(previous.look, edit.after.look)
    }

    private suspend fun snapshot() = Snapshot(settings.appearance.first(), packs.selectedPackages.first())

    private suspend fun restore(before: AppearanceSettings, after: AppearanceSettings) = with(settings) {
        if (before.theme != after.theme) setTheme(before.theme)
        if (before.pitchBlack != after.pitchBlack) setPitchBlack(before.pitchBlack)
        if (before.homeDimPercent != after.homeDimPercent) setWallpaperDim(before.homeDimPercent)
        if (before.listDensity != after.listDensity) setListDensity(before.listDensity)
        if (before.iconShape != after.iconShape) setIconShape(before.iconShape)
        if (before.iconTweaks != after.iconTweaks) setIconTweaks(before.iconTweaks)
        if (before.originalIcons != after.originalIcons) setOriginalIcons(before.originalIcons)
        if (before.fontSize != after.fontSize) setFontSize(before.fontSize)
        if (before.font != after.font) setFont(before.font)
        if (before.customFont != after.customFont) setCustomFontActive(before.customFont != null)
    }

    data class Snapshot(val look: AppearanceSettings, val packages: List<String>)

    data class Edit(val page: SettingsPage, val before: Snapshot, val after: Snapshot) {
        fun availableIn(state: SettingsUiState) = page == state.page && after.look == state.appearance &&
            after.packages == state.selectedIconPacks
    }
}
