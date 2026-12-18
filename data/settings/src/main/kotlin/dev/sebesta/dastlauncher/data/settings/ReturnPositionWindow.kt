package dev.sebesta.dastlauncher.data.settings

import java.time.Duration

private const val FIFTEEN_SECONDS = 15L
private const val THIRTY_SECONDS = 30L

/**
 * How long returning to the launcher restores the row an app was launched from (queue item 17).
 * [ThirtySeconds] is Daniel's default: a quick return lands exactly where the launch happened, a later
 * one starts at favourites. [Off] never restores. Stored by [name]; an unknown stored name falls back
 * to the default like every other setting.
 */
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
