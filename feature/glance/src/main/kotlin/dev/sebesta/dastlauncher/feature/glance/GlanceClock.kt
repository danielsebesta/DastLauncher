package dev.sebesta.dastlauncher.feature.glance

import kotlinx.coroutines.flow.Flow

internal interface GlanceClock {
    val changes: Flow<Unit>

    fun nowMillis(): Long

    fun clockText(millis: Long): String

    fun dateText(millis: Long): String

    fun dateDotsText(millis: Long): String

    fun timeText(millis: Long): String
}
