package dev.sebesta.dastlauncher.data.shortcuts

import dev.sebesta.dastlauncher.core.common.IoDispatcher
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.ProfileKind
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class PlatformShortcutRepository @Inject constructor(
    private val platform: ShortcutPlatform,
    @IoDispatcher private val io: CoroutineDispatcher,
) : ShortcutRepository {
    private val cache = ConcurrentHashMap<AppEntryId, List<AppShortcut>>()

    init {
        platform.onShortcutsChanged { packageName -> cache.keys.removeIf { it.packageName == packageName } }
    }

    override fun isHost(): Boolean = platform.isHost()

    override fun cached(app: AppEntry): List<AppShortcut>? {
        if (!platform.isHost()) return emptyList()
        return cache[app.id]
    }

    override suspend fun load(app: AppEntry): List<AppShortcut> {
        if (!platform.isHost()) return emptyList()
        cache[app.id]?.let { return it }
        val read = withContext(io) { platform.query(app.id) }
        // Nothing about a Private Space app stays in memory once its popup is gone.
        if (app.profileKind != ProfileKind.Private) cache[app.id] = read
        return read
    }

    override fun start(app: AppEntryId, shortcutId: String): Boolean = platform.start(app, shortcutId)
}
