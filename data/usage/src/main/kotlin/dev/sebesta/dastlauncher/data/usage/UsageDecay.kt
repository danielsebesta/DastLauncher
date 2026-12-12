package dev.sebesta.dastlauncher.data.usage

import kotlin.math.pow

internal object UsageDecay {
    private const val MILLIS_PER_DAY = 86_400_000.0

    fun decayed(record: UsageRecord, nowMillis: Long, halfLifeDays: Int): Double {
        val elapsedDays = (nowMillis - record.lastUsedMillis).coerceAtLeast(0) / MILLIS_PER_DAY
        return record.score * 0.5.pow(elapsedDays / halfLifeDays)
    }
}
