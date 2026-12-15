package dev.sebesta.dastlauncher.feature.glance.summary

import dev.sebesta.dastlauncher.core.model.ProfileKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import dev.sebesta.dastlauncher.data.notifications.model.ProfileKind as NotificationProfileKind

/** Grouping, counting, ordering and redaction of the notification summary (notifications spec §2.9). */
class SummarizeNotificationsTest {
    private val chat = appEntry("dev.example.chat", "Chat")
    private val mail = appEntry("dev.example.mail", "Mail")

    @Test
    fun `each app becomes one group with its count and its notifications newest first`() {
        val groups = summarizeNotifications(
            listOf(sheet(chat.id.packageName, listOf(entry("old", 1), entry("new", 5), entry("mid", 3)))),
            indexOf(chat),
        )

        val group = groups.single()
        assertEquals(chat.id, group.appId)
        assertEquals("Chat", group.label)
        assertEquals(3, group.count)
        assertEquals(listOf("new", "mid", "old"), group.notifications.map { it.key })
        assertEquals(5L, group.postedAtMillis)
    }

    @Test
    fun `an app shows the lock-screen title and text of each of its notifications`() {
        val groups = summarizeNotifications(
            listOf(
                sheet(
                    chat.id.packageName,
                    listOf(entry("a", 2, title = "Alice", lockScreenText = "On my way")),
                ),
            ),
            indexOf(chat),
        )

        val notification = groups.single().notifications.single()
        assertEquals("Alice", notification.title)
        assertEquals("On my way", notification.text)
        assertFalse(notification.contentsHidden)
    }

    @Test
    fun `apps are ordered by their newest notification, newest first`() {
        val groups = summarizeNotifications(
            listOf(
                sheet(chat.id.packageName, listOf(entry("c", 10))),
                sheet(mail.id.packageName, listOf(entry("m", 20))),
            ),
            indexOf(chat, mail),
        )

        assertEquals(listOf("Mail", "Chat"), groups.map { it.label })
    }

    @Test
    fun `an app with an older newest notification sorts below one with a newer`() {
        val groups = summarizeNotifications(
            listOf(
                sheet(mail.id.packageName, listOf(entry("m", 30), entry("m2", 40))),
                sheet(chat.id.packageName, listOf(entry("c", 50))),
            ),
            indexOf(chat, mail),
        )

        assertEquals(listOf("Chat", "Mail"), groups.map { it.label })
        assertEquals(listOf("m2", "m"), groups[1].notifications.map { it.key })
    }

    @Test
    fun `apps with the same time are ordered by name`() {
        val groups = summarizeNotifications(
            listOf(
                sheet(mail.id.packageName, listOf(entry("m", 7))),
                sheet(chat.id.packageName, listOf(entry("c", 7))),
            ),
            indexOf(chat, mail),
        )

        assertEquals(listOf("Chat", "Mail"), groups.map { it.label })
    }

    @Test
    fun `a secret or private notification keeps its place but shows no contents`() {
        val groups = summarizeNotifications(
            listOf(
                sheet(
                    chat.id.packageName,
                    listOf(
                        entry("hidden", 9, lockScreenTitle = null, lockScreenText = null),
                        entry("public", 1, title = "Shown", lockScreenText = "Also shown"),
                    ),
                ),
            ),
            indexOf(chat),
        )

        val group = groups.single()
        assertEquals(2, group.count)
        assertTrue(group.notifications.first().contentsHidden)
        assertNull(group.notifications.first().title)
        assertNull(group.notifications.first().text)
    }

    @Test
    fun `a private notification with a public version shows only the public title`() {
        val groups = summarizeNotifications(
            listOf(
                sheet(
                    chat.id.packageName,
                    listOf(entry("p", 1, title = "Alice", lockScreenTitle = "New message", lockScreenText = "1 new")),
                ),
            ),
            indexOf(chat),
        )

        val notification = groups.single().notifications.single()
        assertEquals("New message", notification.title)
        assertEquals("1 new", notification.text)
    }

    @Test
    fun `silent notifications stay out of the summary`() {
        val groups = summarizeNotifications(
            listOf(
                sheet(chat.id.packageName, primary = listOf(entry("loud", 1)), silent = listOf(entry("quiet", 9))),
                sheet(mail.id.packageName, primary = emptyList(), silent = listOf(entry("only-quiet", 9))),
            ),
            indexOf(chat, mail),
        )

        assertEquals(1, groups.single().count)
        assertEquals("loud", groups.single().notifications.single().key)
    }

    @Test
    fun `each notification carries whether it can be dismissed`() {
        val groups = summarizeNotifications(
            listOf(sheet(chat.id.packageName, listOf(entry("a", 1), entry("ongoing", 2, clearable = false)))),
            indexOf(chat),
        )

        assertEquals(
            mapOf("ongoing" to false, "a" to true),
            groups.single().notifications.associate { it.key to it.clearable },
        )
    }

    @Test
    fun `private space notifications never appear`() {
        val secretApp = appEntry("dev.example.diary", "Diary", PRIVATE_SERIAL, ProfileKind.Private)
        val groups = summarizeNotifications(
            listOf(
                sheet(
                    secretApp.id.packageName,
                    listOf(entry("p", 1)),
                    serial = PRIVATE_SERIAL,
                    kind = NotificationProfileKind.PRIVATE,
                ),
            ),
            indexOf(secretApp),
        )

        assertTrue(groups.isEmpty())
    }

    @Test
    fun `a work app is its own group, marked as work`() {
        val workChat = appEntry(chat.id.packageName, "Chat", WORK_SERIAL, ProfileKind.Work)
        val groups = summarizeNotifications(
            listOf(
                sheet(chat.id.packageName, listOf(entry("personal", 1))),
                sheet(
                    chat.id.packageName,
                    listOf(entry("work", 2)),
                    serial = WORK_SERIAL,
                    kind = NotificationProfileKind.WORK,
                ),
            ),
            indexOf(chat, workChat),
        )

        assertEquals(listOf(true, false), groups.map { it.workProfile })
        assertEquals(listOf(WORK_SERIAL, PERSONAL_SERIAL), groups.map { it.appId.profileSerial })
    }

    @Test
    fun `an app without a launcher entry or DastLauncher itself is left out`() {
        val self = appEntry("dev.sebesta.dastlauncher", "DastLauncher", isSelf = true)
        val groups = summarizeNotifications(
            listOf(
                sheet("android", listOf(entry("system", 1))),
                sheet(self.id.packageName, listOf(entry("own", 1))),
            ),
            indexOf(self),
        )

        assertTrue(groups.isEmpty())
    }

    @Test
    fun `a group never prints its label, title, text or keys`() {
        val labelled = appEntry("dev.example.chat", SENTINEL_LABEL)
        val group = summarizeNotifications(
            listOf(
                sheet(
                    labelled.id.packageName,
                    listOf(entry(SENTINEL_KEY, 1, title = SENTINEL_TITLE, lockScreenText = SENTINEL_BODY)),
                ),
            ),
            indexOf(labelled),
        ).single()
        val state = NotificationSummaryUiState(open = true, accessGranted = true, groups = listOf(group))

        listOf(group.toString(), group.notifications.single().toString(), state.toString()).forEach { printed ->
            listOf(SENTINEL_TITLE, SENTINEL_BODY, SENTINEL_KEY, SENTINEL_LABEL, labelled.id.packageName).forEach {
                assertFalse("printed form leaks $it", printed.contains(it))
            }
        }
    }
}
