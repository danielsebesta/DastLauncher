package dev.sebesta.dastlauncher.data.notifications

import dev.sebesta.dastlauncher.core.model.AppIndex
import java.util.concurrent.ConcurrentHashMap

internal class NotificationLabels {
    private class Known(val index: AppIndex) {
        val labels = ConcurrentHashMap<Pair<String, String>, String>()
    }

    @Volatile
    private var known: Known? = null

    fun of(packageName: String, profileId: String, index: AppIndex, lookUp: () -> String): String {
        val current = known?.takeIf { it.index === index } ?: Known(index).also { known = it }
        return current.labels.getOrPut(packageName to profileId, lookUp)
    }
}
