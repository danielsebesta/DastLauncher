package dev.sebesta.dastlauncher.feature.glance

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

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
