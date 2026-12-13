package dev.sebesta.dastlauncher.data.notifications.notices

import org.junit.Assert.assertEquals
import org.junit.Test

class ClassifyNotificationVisibilityTest {
    @Test
    fun ownPackageIsDropped() {
        assertEquals(
            NotificationVisibility.Drop,
            classifyNotificationVisibility(NotificationVisibilityInput(isOwnPackage = true)),
        )
    }

    @Test
    fun groupSummaryWithActiveChildIsDropped() {
        assertEquals(
            NotificationVisibility.Drop,
            classifyNotificationVisibility(
                NotificationVisibilityInput(
                    isGroupSummary = true,
                    hasActiveGroupChild = true,
                ),
            ),
        )
    }

    @Test
    fun groupSummaryWithoutChildrenIsKept() {
        assertEquals(
            NotificationVisibility.HomePreview,
            classifyNotificationVisibility(
                NotificationVisibilityInput(
                    isGroupSummary = true,
                    hasActiveGroupChild = false,
                    importance = NoticeImportance.HIGH,
                ),
            ),
        )
    }

    @Test
    fun blankContentIsDropped() {
        assertEquals(
            NotificationVisibility.Drop,
            classifyNotificationVisibility(NotificationVisibilityInput(isBlankContent = true)),
        )
    }

    @Test
    fun suspendedAppIsDropped() {
        assertEquals(
            NotificationVisibility.Drop,
            classifyNotificationVisibility(NotificationVisibilityInput(isSuspendedApp = true)),
        )
    }

    @Test
    fun pausedWorkProfileIsDropped() {
        assertEquals(
            NotificationVisibility.Drop,
            classifyNotificationVisibility(NotificationVisibilityInput(isWorkProfilePaused = true)),
        )
    }

    @Test
    fun lockedPrivateSpaceIsDropped() {
        assertEquals(
            NotificationVisibility.Drop,
            classifyNotificationVisibility(NotificationVisibilityInput(isPrivateSpaceLocked = true)),
        )
    }

    @Test
    fun mediaSessionIsRoutedToMediaOnly() {
        assertEquals(
            NotificationVisibility.MediaOnly,
            classifyNotificationVisibility(
                NotificationVisibilityInput(
                    hasMediaSession = true,
                    importance = NoticeImportance.HIGH,
                ),
            ),
        )
    }

    @Test
    fun mediaNotificationIsExcludedFromHomePreview() {
        val visibility = classifyNotificationVisibility(
            NotificationVisibilityInput(
                hasMediaSession = true,
                importance = NoticeImportance.HIGH,
            ),
        )

        assertEquals(NotificationVisibility.MediaOnly, visibility)
    }

    @Test
    fun normalNotificationShowsHomePreview() {
        assertEquals(
            NotificationVisibility.HomePreview,
            classifyNotificationVisibility(
                NotificationVisibilityInput(importance = NoticeImportance.DEFAULT),
            ),
        )
    }

    @Test
    fun silentLowIsAppSheetOnlyByDefault() {
        assertEquals(
            NotificationVisibility.AppSheetOnly,
            classifyNotificationVisibility(
                NotificationVisibilityInput(importance = NoticeImportance.LOW),
            ),
        )
    }

    @Test
    fun silentLowWithShowOnHomeSettingShowsHomePreview() {
        assertEquals(
            NotificationVisibility.HomePreview,
            classifyNotificationVisibility(
                NotificationVisibilityInput(
                    importance = NoticeImportance.LOW,
                    showSilentOnHome = true,
                ),
            ),
        )
    }

    @Test
    fun silentMinStaysAppSheetOnlyEvenWhenShowOnHomeIsOn() {
        assertEquals(
            NotificationVisibility.AppSheetOnly,
            classifyNotificationVisibility(
                NotificationVisibilityInput(
                    importance = NoticeImportance.MIN,
                    showSilentOnHome = true,
                ),
            ),
        )
    }

    @Test
    fun ongoingIsAppSheetOnlyByDefault() {
        assertEquals(
            NotificationVisibility.AppSheetOnly,
            classifyNotificationVisibility(
                NotificationVisibilityInput(
                    importance = NoticeImportance.HIGH,
                    isOngoing = true,
                ),
            ),
        )
    }

    @Test
    fun ongoingWithShowOnHomeSettingShowsHomePreview() {
        assertEquals(
            NotificationVisibility.HomePreview,
            classifyNotificationVisibility(
                NotificationVisibilityInput(
                    importance = NoticeImportance.HIGH,
                    isOngoing = true,
                    showOngoingOnHome = true,
                ),
            ),
        )
    }

    @Test
    fun ongoingProgressWithoutShowOnHomeIsAppSheetOnlyButKeepsTheRing() {
        val input = NotificationVisibilityInput(
            importance = NoticeImportance.DEFAULT,
            isOngoing = true,
            hasActiveProgress = true,
            showOngoingOnHome = false,
        )
        assertEquals(NotificationVisibility.AppSheetOnly, classifyNotificationVisibility(input))
        assertEquals(true, notificationShowsProgressRing(input))
    }

    @Test
    fun progressOnADroppedOrMediaNoticeDoesNotDrawARing() {
        assertEquals(
            false,
            notificationShowsProgressRing(
                NotificationVisibilityInput(isBlankContent = true, hasActiveProgress = true),
            ),
        )
        assertEquals(
            false,
            notificationShowsProgressRing(
                NotificationVisibilityInput(hasMediaSession = true, hasActiveProgress = true),
            ),
        )
    }

    @Test
    fun ongoingProgressWithShowOnHomeShowsHomePreview() {
        assertEquals(
            NotificationVisibility.HomePreview,
            classifyNotificationVisibility(
                NotificationVisibilityInput(
                    importance = NoticeImportance.DEFAULT,
                    isOngoing = true,
                    hasActiveProgress = true,
                    showOngoingOnHome = true,
                ),
            ),
        )
    }

    @Test
    fun secretVisibilityCountsBadgeWithoutHomeText() {
        assertEquals(
            NotificationVisibility.BadgeWithoutHomeText,
            classifyNotificationVisibility(
                NotificationVisibilityInput(
                    importance = NoticeImportance.HIGH,
                    isSecretVisibility = true,
                ),
            ),
        )
    }

    @Test
    fun systemRedactedOmitsHomePreviewButKeepsBadge() {
        assertEquals(
            NotificationVisibility.BadgeWithoutHomeText,
            classifyNotificationVisibility(
                NotificationVisibilityInput(
                    importance = NoticeImportance.HIGH,
                    isSystemRedacted = true,
                ),
            ),
        )
    }

    @Test
    fun dndSuppressedIsAppSheetOnlyWhenRespectingDnd() {
        assertEquals(
            NotificationVisibility.AppSheetOnly,
            classifyNotificationVisibility(
                NotificationVisibilityInput(
                    importance = NoticeImportance.HIGH,
                    isSuppressedByDnd = true,
                    respectDoNotDisturb = true,
                ),
            ),
        )
    }

    @Test
    fun dndSuppressedStillCountsWhenNotRespectingDnd() {
        assertEquals(
            NotificationVisibility.HomePreview,
            classifyNotificationVisibility(
                NotificationVisibilityInput(
                    importance = NoticeImportance.HIGH,
                    isSuppressedByDnd = true,
                    respectDoNotDisturb = false,
                ),
            ),
        )
    }

    @Test
    fun privateSpaceNotificationNeverShowsHomePreview() {
        assertEquals(
            NotificationVisibility.BadgeWithoutHomeText,
            classifyNotificationVisibility(
                NotificationVisibilityInput(
                    importance = NoticeImportance.HIGH,
                    isPrivateSpaceProfile = true,
                ),
            ),
        )
    }
}
