package dev.sebesta.dastlauncher.data.settings

import java.time.Duration

private const val FIVE = 5L
private const val FIFTEEN = 15L
private const val THIRTY = 30L

enum class MediaCardPauseLinger(
    val duration: Duration?,
) {
    Off(Duration.ZERO),
    OneMinute(Duration.ofMinutes(1)),
    FiveMinutes(Duration.ofMinutes(FIVE)),
    FifteenMinutes(Duration.ofMinutes(FIFTEEN)),
    ThirtyMinutes(Duration.ofMinutes(THIRTY)),
    UntilDismissed(null),
    ;

    companion object {
        val default: MediaCardPauseLinger = FifteenMinutes

        fun fromStored(name: String?): MediaCardPauseLinger =
            entries.firstOrNull { it.name == name } ?: default
    }
}
