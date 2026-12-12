package dev.sebesta.dastlauncher.core.designsystem.catalog

/** Every component, in the order the catalogue shows them. The screenshot tests record each one. */
internal val ComponentSpecimens = listOf(
    ComponentSpecimen("AppRow") { AppRowSpecimen() },
    ComponentSpecimen("AppIconContainer") { AppIconContainerSpecimen() },
    ComponentSpecimen("IconShapes") { IconShapesSpecimen() },
    ComponentSpecimen("ProfileBadge") { ProfileBadgeSpecimen() },
    ComponentSpecimen("NotificationPreviewLine") { NotificationPreviewLineSpecimen() },
    ComponentSpecimen("NotificationCountBadge") { NotificationCountBadgeSpecimen() },
    ComponentSpecimen("LetterBubble") { LetterBubbleSpecimen() },
    ComponentSpecimen("SectionHeader") { SectionHeaderSpecimen() },
    ComponentSpecimen("SettingsSwitchRow") { SettingsSwitchRowSpecimen() },
    ComponentSpecimen("SettingsNavigationRow") { SettingsNavigationRowSpecimen() },
    ComponentSpecimen("SettingsValueRow") { SettingsValueRowSpecimen() },
    ComponentSpecimen("InlineBanner") { InlineBannerSpecimen() },
    ComponentSpecimen("EmptyState") { EmptyStateSpecimen() },
    ComponentSpecimen("OnWallpaperRoles") { OnWallpaperRolesSpecimen() },
)
