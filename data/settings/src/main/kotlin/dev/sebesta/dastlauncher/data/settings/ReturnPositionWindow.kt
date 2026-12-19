package dev.sebesta.dastlauncher.data.settings

import java.time.Duration

private const val FIFTEEN_SECONDS = 15L
private const val THIRTY_SECONDS = 30L

enum class ReturnPositionWindow(
    val duration: Duration,
) {
    Off(Duration.ZERO),
    FifteenSeconds(Duration.ofSeconds(FIFTEEN_SECONDS)),
    ThirtySeconds(Duration.ofSeconds(THIRTY_SECONDS)),
    OneMinute(Duration.ofMinutes(1)),
    TwoMinutes(Duration.ofMinutes(2)),
    ;

    companion object {
        val default: ReturnPositionWindow = ThirtySeconds

        fun fromStored(name: String?): ReturnPositionWindow =
            entries.firstOrNull { it.name == name } ?: default
    }
}
