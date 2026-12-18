package dev.sebesta.dastlauncher.data.settings

import java.time.Duration

private const val FIVE = 5L
private const val FIFTEEN = 15L
private const val THIRTY = 30L

/**
 * How long the media card stays after playback pauses (queue item 24): pausing must not make the player vanish
 * at once, and the card then leaves on the spring. [FifteenMinutes] is the long-standing default. [Off]
 * collapses the card immediately on pause, [UntilDismissed] keeps it until the session goes or the user hides
 * it. Stored by [name]; an unknown stored name falls back to the default like every other setting.
 */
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
