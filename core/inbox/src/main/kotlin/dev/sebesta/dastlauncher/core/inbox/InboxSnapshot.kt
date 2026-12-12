package dev.sebesta.dastlauncher.core.inbox

/**
 * What Home and the private section may show right now.
 * Private Space rows are separate so they cannot land on Home favourites, folders, or search.
 */
data class InboxSnapshot(
    val homePreviews: List<HomePreview>,
    val badges: List<BadgeCount>,
    val sheets: List<AppSheet>,
    val progress: List<AppProgress>,
    val privateSpaceBadges: List<BadgeCount>,
    val privateSpaceSheets: List<AppSheet>,
    val privateSpaceProgress: List<AppProgress>,
)
