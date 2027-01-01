package dev.sebesta.dastlauncher.data.shortcuts

import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import dev.sebesta.dastlauncher.core.common.IoDispatcher
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.ProfileKind
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class PlatformShortcutRepository @Inject constructor(
    private val platform: ShortcutPlatform,
    @IoDispatcher private val io: CoroutineDispatcher,
) : ShortcutRepository {
    private val cache = MemoryLru<AppEntryId, List<AppShortcut>>(CACHE_ENTRY_BUDGET) { 1 }
    private val icons = MemoryLru<ShortcutIconKey, ShortcutIconSlot>(ICON_BUDGET_BYTES) { it.byteCount }

    init {
        platform.onShortcutsChanged { packageName -> dropCache(packageName) }
    }

    override fun isHost(): Boolean = platform.isHost()

    override fun cached(app: AppEntry): List<AppShortcut>? {
        if (!platform.isHost()) return emptyList()
        if (app.isProfilePaused) {
            dropProfile(app.id.profileSerial)
            return emptyList()
        }
        return cache[app.id]
    }

    override suspend fun load(app: AppEntry): List<AppShortcut> {
        if (!platform.isHost()) return emptyList()
        if (app.isProfilePaused) {
            dropProfile(app.id.profileSerial)
            return emptyList()
        }
        cache[app.id]?.let { return it }
        val read = withContext(io) { platform.query(app.id) }
        if (app.profileKind != ProfileKind.Private) cache.put(app.id, read)
        return read
    }

    override suspend fun icon(app: AppEntry, shortcutId: String, sizePx: Int): Bitmap? {
        if (sizePx <= 0 || !platform.isHost()) return null
        if (app.isProfilePaused) {
            dropProfile(app.id.profileSerial)
            return null
        }
        val key = ShortcutIconKey(app.id.packageName, shortcutId, app.id.profileSerial, sizePx)
        icons[key]?.let { return it.bitmap }
        val read = withContext(io) { platform.icon(app.id, shortcutId, sizePx) }
        if (app.profileKind != ProfileKind.Private) icons.put(key, ShortcutIconSlot(read))
        return read
    }

    override suspend fun symbol(app: AppEntry, shortcutId: String): Drawable? {
        if (app.isProfilePaused || !platform.isHost()) return null
        return withContext(io) { platform.symbol(app.id, shortcutId) }
    }

    override fun start(app: AppEntryId, shortcutId: String): Boolean = platform.start(app, shortcutId)

    override fun canPin(app: AppEntryId, shortcutId: String): Boolean =
        platform.isHost() && platform.canPin(app, shortcutId)

    override fun reportPinnedSet(app: AppEntryId, shortcutIds: List<String>) {
        if (!platform.isHost()) return
        platform.reportPinnedSet(app, shortcutIds)
        dropCache(app.packageName)
    }

    private fun dropCache(packageName: String) {
        cache.removeIf { it.packageName == packageName }
        icons.removeIf { it.packageName == packageName }
    }

    private fun dropProfile(profileSerial: Long) {
        cache.removeIf { it.profileSerial == profileSerial }
        icons.removeIf { it.profileSerial == profileSerial }
    }

    private companion object {
        const val CACHE_ENTRY_BUDGET = 64

        const val ICON_BUDGET_BYTES = 4 * 1024 * 1024
    }
}
