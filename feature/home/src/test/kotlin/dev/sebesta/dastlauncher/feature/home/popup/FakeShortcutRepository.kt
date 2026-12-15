package dev.sebesta.dastlauncher.feature.home.popup

import android.graphics.Bitmap
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.shortcuts.AppShortcut
import dev.sebesta.dastlauncher.data.shortcuts.PinRequestResult
import dev.sebesta.dastlauncher.data.shortcuts.ShortcutRepository
import kotlinx.coroutines.delay

/** Shortcuts the test controls: [cache] is what is already in memory, [read] is what a read finds after [readTime]. */
internal class FakeShortcutRepository : ShortcutRepository {
    var host = true
    var cache: List<AppShortcut>? = null
    var read: List<AppShortcut> = emptyList()
    var readTime = 0L
    var startResult = true
    var pinResult = PinRequestResult.Requested
    val reads = mutableListOf<AppEntryId>()
    val started = mutableListOf<Pair<AppEntryId, String>>()
    val pinRequests = mutableListOf<Pair<AppEntryId, String>>()
    val reportedSets = mutableListOf<Pair<AppEntryId, List<String>>>()

    override fun isHost(): Boolean = host

    override fun cached(app: AppEntry): List<AppShortcut>? = if (host) cache else emptyList()

    override suspend fun load(app: AppEntry): List<AppShortcut> {
        if (!host) return emptyList()
        reads += app.id
        delay(readTime)
        return read
    }

    override suspend fun icon(app: AppEntry, shortcutId: String, sizePx: Int): Bitmap? = null

    override fun start(app: AppEntryId, shortcutId: String): Boolean {
        started += app to shortcutId
        return startResult
    }

    override fun requestPin(app: AppEntryId, shortcutId: String): PinRequestResult {
        pinRequests += app to shortcutId
        return pinResult
    }

    override fun reportPinnedSet(app: AppEntryId, shortcutIds: List<String>) {
        reportedSets += app to shortcutIds
    }

    companion object {
        fun shortcut(id: String, manifest: Boolean = true, enabled: Boolean = true) = AppShortcut(
            id = id,
            shortLabel = id.replaceFirstChar(Char::uppercase),
            longLabel = "",
            rank = 0,
            isManifest = manifest,
            isDynamic = !manifest,
            isEnabled = enabled,
            isPinned = false,
        )
    }
}
