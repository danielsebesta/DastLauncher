package dev.sebesta.dastlauncher.data.search.settings

import android.content.Context
import android.os.LocaleList

/**
 * Caches what [build] resolves from the app's resources, keyed by the app's current locales: the first read builds
 * it, a read after the per-app language changed builds it again, and reads in between reuse the built value. The
 * key is cheap to read, so a caller may ask on every search and a language switch needs no configuration callback:
 * the next search already sees it.
 */
internal class LocaleKeyed<T>(private val context: Context, private val build: (Context) -> T) {
    private var cached: Pair<LocaleList, T>? = null

    fun get(): T = synchronized(this) {
        val current = context.resources.configuration.locales
        cached?.takeIf { it.first == current }?.second ?: build(context).also { cached = current to it }
    }
}
