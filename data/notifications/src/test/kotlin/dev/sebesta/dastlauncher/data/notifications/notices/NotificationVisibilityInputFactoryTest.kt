package dev.sebesta.dastlauncher.data.notifications.notices

import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.AppIndexStatus
import dev.sebesta.dastlauncher.core.model.AppProfile
import dev.sebesta.dastlauncher.core.model.PrivateSpace
import dev.sebesta.dastlauncher.data.notifications.inbox.AppTarget
import dev.sebesta.dastlauncher.data.notifications.inbox.IncomingNotification
import dev.sebesta.dastlauncher.data.notifications.inbox.NotificationContent
import dev.sebesta.dastlauncher.data.notifications.inbox.NotificationImportance
import dev.sebesta.dastlauncher.data.notifications.inbox.NotificationRanking
import dev.sebesta.dastlauncher.data.notifications.inbox.NotificationSettings
import dev.sebesta.dastlauncher.data.notifications.model.ProfileKind
import dev.sebesta.dastlauncher.data.notifications.model.ProfileRef
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import dev.sebesta.dastlauncher.core.model.ProfileKind as ModelProfileKind

/** The production derivation of the classifier input from the app index (spec §2.7). */
class NotificationVisibilityInputFactoryTest {
    private fun index(
        privateSpace: PrivateSpace? = null,
        workPaused: Boolean = false,
        status: AppIndexStatus = AppIndexStatus.Ready,
    ) = AppIndex(
        status = status,
        sections = emptyList(),
        profiles = listOf(
            AppProfile(PERSONAL_SERIAL, ModelProfileKind.Personal, isPaused = false),
            AppProfile(WORK_SERIAL, ModelProfileKind.Work, isPaused = workPaused),
        ),
        canPauseProfiles = true,
        privateSpace = privateSpace,
    )

    private fun notification(serial: Long, kind: ProfileKind): IncomingNotification = IncomingNotification(
        key = "key-$serial",
        app = AppTarget("com.example.chat", "Chat", ProfileRef(serial.toString(), kind)),
        postedAtMillis = 1_000L,
        content = NotificationContent(title = "Anna", body = "On my way"),
        ranking = NotificationRanking(NotificationImportance.HIGH),
    )

    private fun input(
        index: AppIndex,
        serial: Long,
        kind: ProfileKind,
    ) = index.notificationVisibilityInput(
        notification(serial, kind),
        ownPackageName = "dev.sebesta.dastlauncher",
        hasActiveGroupChild = false,
        settings = NotificationSettings(),
    )

    @Test
    fun `a locked private profile derives locked facts and drops`() {
        val facts = index(PrivateSpace(PRIVATE_SERIAL, isLocked = true, null, emptyList()))
            .notificationPrivateFacts(PRIVATE_SERIAL)

        assertTrue(facts.isPrivateSpaceProfile)
        assertTrue(facts.isPrivateSpaceLocked)
        assertTrue(facts.isProfileKnown)
        val built = input(
            index(PrivateSpace(PRIVATE_SERIAL, true, null, emptyList())),
            PRIVATE_SERIAL,
            ProfileKind.PRIVATE,
        )
        assertTrue(built.isPrivateSpaceLocked)
        assertEquals(NotificationVisibility.Drop, classifyNotificationVisibility(built))
    }

    @Test
    fun `an unlocked private profile keeps badge and sheet without a home preview`() {
        val built = input(
            index(PrivateSpace(PRIVATE_SERIAL, isLocked = false, null, emptyList())),
            PRIVATE_SERIAL,
            ProfileKind.PRIVATE,
        )

        assertTrue(built.isPrivateSpaceProfile)
        assertFalse(built.isPrivateSpaceLocked)
        assertEquals(NotificationVisibility.BadgeWithoutHomeText, classifyNotificationVisibility(built))
    }

    @Test
    fun `an unknown serial of a ready index is private and locked`() {
        val ready = index()
        val facts = ready.notificationPrivateFacts(UNKNOWN_SERIAL)

        assertTrue(facts.isPrivateSpaceProfile)
        assertTrue(facts.isPrivateSpaceLocked)
        assertFalse(facts.isProfileKnown)
        assertTrue(facts.dropsAsLockedPrivate(ready.status))
        assertEquals(
            NotificationVisibility.Drop,
            classifyNotificationVisibility(input(ready, UNKNOWN_SERIAL, ProfileKind.CLONE)),
        )
    }

    @Test
    fun `an unknown serial while loading drops nothing yet`() {
        val loading = index(status = AppIndexStatus.Loading)
        val facts = loading.notificationPrivateFacts(UNKNOWN_SERIAL)

        assertFalse(facts.dropsAsLockedPrivate(loading.status))
        assertFalse(input(loading, UNKNOWN_SERIAL, ProfileKind.CLONE).isPrivateSpaceLocked)
    }

    @Test
    fun `a paused work profile derives paused facts and drops`() {
        val paused = index(workPaused = true)

        assertTrue(paused.notificationPrivateFacts(WORK_SERIAL).isWorkProfilePaused)
        assertEquals(
            NotificationVisibility.Drop,
            classifyNotificationVisibility(input(paused, WORK_SERIAL, ProfileKind.WORK)),
        )
        assertFalse(index().notificationPrivateFacts(PERSONAL_SERIAL).isWorkProfilePaused)
        assertFalse(index().notificationPrivateFacts(PERSONAL_SERIAL).isPrivateSpaceProfile)
    }

    @Test
    fun `the facts print no serial and no label`() {
        val printed = index(PrivateSpace(PRIVATE_SERIAL, true, null, emptyList()))
            .notificationPrivateFacts(PRIVATE_SERIAL)
            .toString()

        assertFalse(printed.contains(PRIVATE_SERIAL.toString()))
        assertFalse(printed.contains("Chat"))
    }

    private companion object {
        const val PERSONAL_SERIAL = 0L
        const val WORK_SERIAL = 10L
        const val PRIVATE_SERIAL = 20L
        const val UNKNOWN_SERIAL = 99L
    }
}
