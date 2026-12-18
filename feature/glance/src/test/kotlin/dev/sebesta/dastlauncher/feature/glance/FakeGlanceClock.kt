package dev.sebesta.dastlauncher.feature.glance

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/**
 * A clock the test drives: [moment] is the wall time it reports, and [tick] stands for the system saying that the
 * time, the date, the zone, the locale, the next alarm or the battery changed.
 *
 * The text still comes from [GlanceTimeText], so the locale and 12- or 24-hour tests exercise the real formatting.
 */
internal class FakeGlanceClock(private val text: GlanceTimeText) : GlanceClock {
    private val ticks = MutableStateFlow(0)

    var moment: Long = 0L

    override val changes: Flow<Unit> = ticks.map { }

    override fun nowMillis(): Long = moment

    override fun clockText(millis: Long): String = text.clockText(millis)

    override fun dateText(millis: Long): String = text.dateText(millis)

    override fun dateDotsText(millis: Long): String = text.dateDotsText(millis)

    override fun timeText(millis: Long): String = text.clockText(millis)

    fun tick() {
        ticks.value += 1
    }
}
