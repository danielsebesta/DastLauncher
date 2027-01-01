package dev.sebesta.dastlauncher.data.notifications.inbox
import dev.sebesta.dastlauncher.data.notifications.model.AppSheet

internal data class InboxSnapshot(
    val homePreviews: List<HomePreview>,
    val badges: List<BadgeCount>,
    val sheets: List<AppSheet>,
    val privateSpaceBadges: List<BadgeCount>,
    val privateSpaceSheets: List<AppSheet>,
)
