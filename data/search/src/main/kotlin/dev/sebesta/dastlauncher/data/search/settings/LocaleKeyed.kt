package dev.sebesta.dastlauncher.data.search.settings

import android.content.Context
import android.os.LocaleList

internal class LocaleKeyed<T>(private val context: Context, private val build: (Context) -> T) {
    private var cached: Pair<LocaleList, T>? = null

    fun get(): T = synchronized(this) {
        val current = context.resources.configuration.locales
        cached?.takeIf { it.first == current }?.second ?: build(context).also { cached = current to it }
    }
}
