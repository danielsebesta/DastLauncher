package dev.sebesta.dastlauncher.data.notifications.inbox
import dev.sebesta.dastlauncher.data.notifications.model.ProgressReport
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationRulesTest {
    @Test
    fun ignoredNotificationsAreDropped() {
        val store = notificationStore()
        store.post(sampleNotification(key = "own", app = sampleApp(packageName = OWN_PACKAGE)))
        store.post(sampleNotification(key = "suspended", app = sampleApp(suspended = true)))
        store.post(sampleNotification(key = "empty", content = NotificationContent()))
        store.post(sampleNotification(key = "blank", content = NotificationContent(title = " ", body = "\n")))
        store.post(sampleNotification(key = "media", flags = NotificationFlags(mediaSession = true)))

        assertTrue(store.snapshot().homePreviews.isEmpty())
        assertTrue(store.snapshot().sheets.isEmpty())
    }

    @Test
    fun openingAnAutoCancelNotificationRemovesIt() {
        val store = notificationStore()
        store.post(sampleNotification(key = "gone", flags = NotificationFlags(autoCancel = true)))
        store.onOpened("missing")
        store.onOpened("gone")
        assertTrue(store.snapshot().homePreviews.isEmpty())

        store.post(sampleNotification(key = "stay", flags = NotificationFlags(autoCancel = false)))
        store.onOpened("stay")
        assertEquals("stay", store.snapshot().homePreviews.single().key)
    }

    @Test
    fun badgeCountCapsAtNinetyNine() {
        val store = notificationStore()
        repeat(MAX_VISIBLE_BADGE_COUNT + 1) { index ->
            store.post(
                sampleNotification(
                    key = "n$index",
                    postedAtMillis = index.toLong(),
                    content = NotificationContent(title = "Item", body = "Body $index"),
                ),
            )
        }

        val badge = store.snapshot().badges.single()
        assertEquals(MAX_VISIBLE_BADGE_COUNT, badge.count)
        assertTrue(badge.exceedsCap)
    }

    @Test
    fun doNotDisturbHidesHomeButKeepsTheSheet() {
        val store = notificationStore()
        store.setInterruptionFilter(InterruptionFilter.PRIORITY)
        store.post(
            sampleNotification(
                key = "hidden",
                ranking = NotificationRanking(
                    importance = NotificationImportance.HIGH,
                    matchesInterruptionFilter = false,
                ),
            ),
        )

        val suppressed = store.snapshot()
        assertTrue(suppressed.homePreviews.isEmpty())
        assertTrue(suppressed.badges.isEmpty())
        assertEquals("hidden", suppressed.sheets.single().primary.single().key)

        store.setInterruptionFilter(InterruptionFilter.ALL)
        assertEquals("hidden", store.snapshot().homePreviews.single().key)

        store.setInterruptionFilter(InterruptionFilter.NONE)
        store.updateSettings(NotificationSettings(respectDoNotDisturb = false))
        assertEquals(1, store.snapshot().badges.single().count)
    }

    @Test
    fun secretNotificationIsCountedButHiddenOnHome() {
        val store = notificationStore()
        store.post(sampleNotification(key = "secret", flags = NotificationFlags(secret = true)))

        val snapshot = store.snapshot()
        assertTrue(snapshot.homePreviews.isEmpty())
        assertEquals(1, snapshot.badges.single().count)
        assertEquals("secret", snapshot.sheets.single().primary.single().key)
    }

    @Test
    fun ongoingProgressStaysOffHomeUntilTheSettingIsOn() {
        val store = notificationStore()
        store.post(
            sampleNotification(
                key = "download",
                flags = NotificationFlags(ongoingEvent = true, clearable = false),
                content = NotificationContent(
                    title = "Download",
                    body = "File",
                    progress = ProgressReport(current = 1, max = 2),
                ),
            ),
        )

        val hidden = store.snapshot()
        assertTrue(hidden.homePreviews.isEmpty())
        assertTrue(hidden.badges.isEmpty())
        assertEquals("download", hidden.sheets.single().primary.single().key)
        assertEquals(1f / 2f, hidden.progress.single().fraction ?: 0f, 0f)

        store.updateSettings(NotificationSettings(showOngoingOnHome = true))
        val shown = store.snapshot()
        assertEquals("download", shown.homePreviews.single().key)
        assertTrue(shown.badges.isEmpty())
        assertEquals("download", shown.progress.single().notificationKey)
    }
}
