package dev.sebesta.dastlauncher.data.notifications.notices

/** Where an active notification may appear in the launcher after filtering (spec §2.2). */
internal enum class NotificationVisibility {
    /** Rule 8 — ignored everywhere. */
    Drop,

    /** Rule 9 — media controls only. */
    MediaOnly,

    /** Home preview text, icon badge count, and App sheet. */
    HomePreview,

    /** App sheet only (no Home preview, no badge). */
    AppSheetOnly,

    /** Icon badge without Home preview text; App sheet still lists the notification. */
    BadgeWithoutHomeText,
}
