package dev.sebesta.dastlauncher.feature.search.data

import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.data.search.EntryResult
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.apps.PrivateSpaceSearchEntry
import dev.sebesta.dastlauncher.feature.search.SearchOutcome
import dev.sebesta.dastlauncher.feature.search.model.SearchMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * The synthetic Private Space row (app index rule 55): a locked space unpauses through the platform, no space
 * opens the system settings where one is set up. Null when [result] is not that row, so the caller decides.
 */
internal class PrivateSpaceSearchOpener @Inject constructor(
    private val appIndex: AppIndexRepository,
    private val settingsOpener: PrivateSpaceSettingsOpener,
    @SearchOpenerScope private val unlockScope: CoroutineScope,
) {
    fun openIfSynthetic(result: EntryResult): SearchOutcome? {
        if (result.source != SearchSource.Apps) return null
        return when (result.id) {
            PrivateSpaceSearchEntry.ID_UNLOCK -> unlock()

            PrivateSpaceSearchEntry.ID_SETUP ->
                if (settingsOpener.open()) {
                    SearchOutcome.Opened(
                        null,
                    )
                } else {
                    SearchOutcome.Kept(SearchMessage.NothingCanOpen)
                }

            else -> null
        }
    }

    private fun unlock(): SearchOutcome {
        val serial = appIndex.index.value.privateSpace?.serial ?: return SearchOutcome.Kept(null)
        unlockScope.launch { appIndex.setProfilePaused(serial, paused = false) }
        return SearchOutcome.Opened(null)
    }
}
