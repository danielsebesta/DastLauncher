package dev.sebesta.dastlauncher.feature.search

import javax.inject.Singleton

@Singleton
internal class SearchTextMemory(private val now: () -> Long = System::nanoTime) {
    private var text: String? = null
    private var closedAt = 0L

    fun remember(text: String) {
        this.text = text.ifEmpty { null }
        closedAt = now()
    }

    fun restore(): String {
        val kept = text ?: return ""
        if (now() - closedAt >= WINDOW_NANOS) {
            text = null
            return ""
        }
        return kept
    }

    private companion object {
        const val WINDOW_NANOS = 30_000_000_000L
    }
}
