package dev.sebesta.dastlauncher.feature.home.data

import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.apps.AppShortcut
import dev.sebesta.dastlauncher.data.apps.AppShortcuts
import kotlinx.coroutines.delay

/** Shortcuts the test hands out, and every read and start a screen asks for. */
internal class FakeAppShortcuts : AppShortcuts {
    var shortcuts = emptyList<AppShortcut>()
    var readDelayMillis = 0L
    var canStart = true
    val reads = mutableListOf<AppEntryId>()
    val started = mutableListOf<Pair<AppEntryId, String>>()

    override suspend fun read(id: AppEntryId): List<AppShortcut> {
        reads += id
        delay(readDelayMillis)
        return shortcuts
    }

    override fun start(id: AppEntryId, shortcutId: String): Boolean {
        started += id to shortcutId
        return canStart
    }
}
