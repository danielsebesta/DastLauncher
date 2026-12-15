package dev.sebesta.dastlauncher.feature.search

import javax.inject.Singleton

/**
 * Rule 5: the text of a search that was closed without opening a result comes back when search is reopened within
 * thirty seconds, and is forgotten after that. It lives in memory only; nothing typed is ever written down (rule 66).
 *
 * The clock is monotonic ([System.nanoTime]), so a device that moves its own clock, or a time zone or daylight saving
 * change, cannot make the window longer or shorter than thirty seconds.
 *
 * @param now the monotonic time in nanoseconds
 */
@Singleton
internal class SearchTextMemory(private val now: () -> Long = System::nanoTime) {
    private var text: String? = null
    private var closedAt = 0L

    /** Keeps [text] for the next open; there is nothing to keep of an empty field. */
    fun remember(text: String) {
        this.text = text.ifEmpty { null }
        closedAt = now()
    }

    /** The text to open with: the one kept, while it is younger than thirty seconds. */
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
