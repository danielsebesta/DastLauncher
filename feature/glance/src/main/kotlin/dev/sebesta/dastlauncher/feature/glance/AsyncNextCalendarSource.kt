package dev.sebesta.dastlauncher.feature.glance

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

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
            if (window != fetchedWindow) {
                fetchedWindow = window
                events.value = platform.upcoming(window.fromMillis, window.untilMillis)
            }
        }
    }
}
