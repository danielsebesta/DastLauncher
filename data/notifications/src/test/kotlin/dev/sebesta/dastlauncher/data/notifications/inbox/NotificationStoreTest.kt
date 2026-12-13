package dev.sebesta.dastlauncher.data.notifications.inbox
import dev.sebesta.dastlauncher.data.notifications.model.ProfileKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationStoreTest {
    @Test
    fun postKeepsTheNewestPreviewPerApp() {
        val store = notificationStore()
        store.post(
            sampleNotification(
                key = "older",
                postedAtMillis = 1,
                content = NotificationContent(title = "Old", body = "First"),
            ),
        )
        store.post(
            sampleNotification(
                key = "newer",
                postedAtMillis = 2,
                content = NotificationContent(title = "New", body = "Second"),
            ),
        )

        val snapshot = store.snapshot()

        assertEquals("newer", snapshot.homePreviews.single().key)
        assertEquals("New\nSecond", snapshot.homePreviews.single().text)
        assertEquals(2, snapshot.badges.single().count)
        assertEquals(listOf("newer", "older"), snapshot.sheets.single().primary.map { it.key })
    }

    @Test
    fun replaceUpdatesTheSameKeyInPlace() {
        val store = notificationStore()
        store.post(sampleNotification(key = "a", content = NotificationContent(title = "Hello", body = "First")))
        store.replace(sampleNotification(key = "a", content = NotificationContent(title = "Hello", body = "Second")))

        val updated = store.snapshot()
        assertEquals(1, updated.badges.single().count)
        assertEquals("Hello\nSecond", updated.homePreviews.single().text)
        assertEquals(listOf("a"), updated.sheets.single().primary.map { it.key })

        store.replace(sampleNotification(key = "a", content = NotificationContent()))
        assertTrue(store.snapshot().homePreviews.isEmpty())
        assertTrue(store.snapshot().sheets.isEmpty())
    }

    @Test
    fun removeDropsTheNotification() {
        val store = notificationStore()
        store.post(sampleNotification(key = "a"))

        store.remove("a")

        assertTrue(store.snapshot().homePreviews.isEmpty())
        assertTrue(store.snapshot().badges.isEmpty())
        assertTrue(store.snapshot().sheets.isEmpty())
    }

    @Test
    fun revokeAccessDropsEveryNotification() {
        val store = notificationStore()
        store.post(sampleNotification(key = "a"))
        store.post(sampleNotification(key = "b", app = sampleApp(packageName = "dev.example.mail", label = "Mail")))

        store.revokeAccess()

        val cleared = store.snapshot()
        assertTrue(cleared.homePreviews.isEmpty())
        assertTrue(cleared.badges.isEmpty())
        assertTrue(cleared.sheets.isEmpty())
        assertTrue(cleared.progress.isEmpty())

        store.post(sampleNotification(key = "after"))
        assertEquals("after", store.snapshot().homePreviews.single().key)
    }

    @Test
    fun silentNotificationIsHiddenOnHomeByDefault() {
        val store = notificationStore()
        store.post(
            sampleNotification(
                key = "low",
                ranking = NotificationRanking(importance = NotificationImportance.LOW),
                content = NotificationContent(title = "Muted", body = "Later"),
            ),
        )

        val hidden = store.snapshot()
        assertTrue(hidden.homePreviews.isEmpty())
        assertTrue(hidden.badges.isEmpty())
        assertEquals(listOf("low"), hidden.sheets.single().silent.map { it.key })
        assertTrue(hidden.sheets.single().primary.isEmpty())

        store.updateSettings(NotificationSettings(showSilentOnHome = true))
        store.post(
            sampleNotification(
                key = "min",
                postedAtMillis = 2,
                ranking = NotificationRanking(importance = NotificationImportance.MIN),
                content = NotificationContent(title = "Min", body = "Whisper"),
            ),
        )

        val shown = store.snapshot()
        assertEquals(listOf("low"), shown.homePreviews.map { it.key })
        assertEquals(1, shown.badges.single().count)
        assertFalse(shown.badges.single().exceedsCap)
        assertEquals(setOf("low", "min"), shown.sheets.single().silent.map { it.key }.toSet())
    }

    @Test
    fun workProfileShowsOnHomeAndPrivateSpaceDoesNot() {
        val store = notificationStore()
        val work = sampleProfile(id = "work", kind = ProfileKind.WORK)
        val clone = sampleProfile(id = "clone", kind = ProfileKind.CLONE)
        val privateProfile = sampleProfile(id = "private", kind = ProfileKind.PRIVATE)
        store.post(sampleNotification(key = "personal"))
        store.post(
            sampleNotification(
                key = "work",
                app = sampleApp(packageName = "dev.example.work", label = "Work", profile = work),
            ),
        )
        store.post(
            sampleNotification(
                key = "clone",
                app = sampleApp(packageName = "dev.example.clone", label = "Clone", profile = clone),
            ),
        )
        store.post(
            sampleNotification(
                key = "private",
                app = sampleApp(packageName = "dev.example.vault", label = "Vault", profile = privateProfile),
            ),
        )

        val snapshot = store.snapshot()
        assertEquals(setOf("personal", "work", "clone"), snapshot.homePreviews.map { it.key }.toSet())
        assertFalse(snapshot.sheets.flatMap { it.primary + it.silent }.any { it.key == "private" })
        assertEquals(listOf("private"), snapshot.privateSpaceSheets.flatMap { it.primary }.map { it.key })
        assertEquals(1, snapshot.privateSpaceBadges.single().count)

        store.setProfileAvailable("work", available = false)
        val workPaused = store.snapshot()
        assertFalse(workPaused.homePreviews.any { it.key == "work" })
        assertTrue(workPaused.homePreviews.any { it.key == "personal" })
        assertEquals(listOf("private"), workPaused.privateSpaceSheets.flatMap { it.primary }.map { it.key })
        store.post(
            sampleNotification(
                key = "work-late",
                app = sampleApp(packageName = "dev.example.work", label = "Work", profile = work),
            ),
        )
        assertFalse(store.snapshot().homePreviews.any { it.key == "work-late" })

        store.setProfileAvailable("private", available = false)
        val privateLocked = store.snapshot()
        assertTrue(privateLocked.privateSpaceSheets.isEmpty())
        assertTrue(privateLocked.privateSpaceBadges.isEmpty())
        assertTrue(privateLocked.homePreviews.any { it.key == "personal" })
    }

    @Test
    fun groupSummaryIsHiddenWhileChildrenAreActive() {
        val store = notificationStore()
        val children = NotificationGroup(key = "g")
        val summary = NotificationGroup(key = "g", summary = true)
        store.post(
            sampleNotification(
                key = "summary",
                postedAtMillis = 0,
                flags = NotificationFlags(group = summary),
            ),
        )
        store.post(
            sampleNotification(
                key = "c1",
                postedAtMillis = 1,
                content = NotificationContent(title = "One", body = "Child"),
                flags = NotificationFlags(group = children),
            ),
        )
        store.post(
            sampleNotification(
                key = "c2",
                postedAtMillis = 2,
                content = NotificationContent(title = "Two", body = "Child"),
                flags = NotificationFlags(group = children),
            ),
        )

        val withChildren = store.snapshot()
        assertEquals(2, withChildren.badges.single().count)
        assertEquals("c2", withChildren.homePreviews.single().key)
        assertEquals(listOf("c2", "c1"), withChildren.sheets.single().primary.map { it.key })

        store.remove("c1")
        store.remove("c2")

        val loneSummary = store.snapshot()
        assertEquals(1, loneSummary.badges.single().count)
        assertEquals("summary", loneSummary.homePreviews.single().key)
    }
}
