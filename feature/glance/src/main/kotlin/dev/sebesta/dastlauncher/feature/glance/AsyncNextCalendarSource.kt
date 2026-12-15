package dev.sebesta.dastlauncher.feature.glance

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * The calendar source the slot rules call on the main thread: [upcoming] answers from the last completed fetch and
 * queues the requested window on [scope], so the provider query never runs on the UI thread. While a fetch runs only
 * the newest window is kept, and [changes] emits each time the answer may differ, which is what makes a fetch that
 * lands after the caller returned still reach the header.
 */
@Singleton
internal class AsyncNextCalendarSource @Inject constructor(
    private val platform: PlatformNextCalendarSource,
    @GlanceScope private val scope: CoroutineScope,
) : NextCalendarSource {

    private data class Window(val fromMillis: Long, val untilMillis: Long)

    private val lock = Any()
    private var pending: Window? = null
    private var fetching = false
    private var fetchedWindow: Window? = null
    private val events = MutableStateFlow<List<CalendarEventSnapshot>>(emptyList())

    override val changes: Flow<Unit> = events.map { }

    override fun upcoming(fromMillis: Long, untilMillis: Long): List<CalendarEventSnapshot> {
        request(Window(fromMillis, untilMillis))
        return events.value
    }

    private fun request(window: Window) {
        synchronized(lock) {
            pending = window
            if (fetching) return
            fetching = true
        }
        scope.launch { drain() }
    }

    private suspend fun drain() {
        while (true) {
            val window = synchronized(lock) {
                val next = pending
                pending = null
                if (next == null) fetching = false
                next
            } ?: break
            // The slot asks twice per read with the same window; the second answer is the first fetch's.
            if (window != fetchedWindow) {
                fetchedWindow = window
                events.value = platform.upcoming(window.fromMillis, window.untilMillis)
            }
        }
    }
}
