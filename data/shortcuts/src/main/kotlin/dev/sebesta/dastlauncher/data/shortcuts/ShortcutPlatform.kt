package dev.sebesta.dastlauncher.data.shortcuts

import dev.sebesta.dastlauncher.core.model.AppEntryId

/** The calls [ShortcutRepository] makes into the system, so the caching rules can be tested without it. */
internal interface ShortcutPlatform {
    fun isHost(): Boolean

    /** Empty when the profile is locked, the app is gone or the platform refuses. */
    fun query(app: AppEntryId): List<AppShortcut>

    fun start(app: AppEntryId, shortcutId: String): Boolean

    /** [listener] gets the package name whenever the system says that app's shortcuts changed. */
    fun onShortcutsChanged(listener: (packageName: String) -> Unit)
}
