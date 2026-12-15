package dev.sebesta.dastlauncher.feature.glance.summary.digest

/** The two intent actions of the scheduled summary; the app's manifest and home activity name them. */
object SummaryDigestIntents {
    /** Sent by the alarm to the receiver that posts the summary notification. */
    const val ACTION_FIRE: String = "dev.sebesta.dastlauncher.action.FIRE_NOTIFICATION_SUMMARY"

    /** Sent by the summary notification's tap to home, which then opens the summary sheet. */
    const val ACTION_OPEN: String = "dev.sebesta.dastlauncher.action.OPEN_NOTIFICATION_SUMMARY"
}
