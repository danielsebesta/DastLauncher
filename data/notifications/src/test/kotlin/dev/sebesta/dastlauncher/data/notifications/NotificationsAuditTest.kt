package dev.sebesta.dastlauncher.data.notifications

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.pm.PackageInstaller
import android.graphics.drawable.Drawable
import dev.sebesta.dastlauncher.core.model.AppIndexStatus
import dev.sebesta.dastlauncher.data.notifications.inbox.IncomingReplyAction
import dev.sebesta.dastlauncher.data.notifications.inbox.NotificationImportance
import dev.sebesta.dastlauncher.data.notifications.model.ProfileKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationFactsTest {
    @Test
    fun `unknown and unspecified importance read as default`() {
        assertEquals(NotificationImportance.DEFAULT, notificationImportanceOf(null))
        assertEquals(
            NotificationImportance.DEFAULT,
            notificationImportanceOf(NotificationManager.IMPORTANCE_UNSPECIFIED),
        )
        assertEquals(NotificationImportance.DEFAULT, notificationImportanceOf(-100))
    }

    @Test
    fun `known importance values keep their level`() {
        assertEquals(NotificationImportance.NONE, notificationImportanceOf(NotificationManager.IMPORTANCE_NONE))
        assertEquals(NotificationImportance.MIN, notificationImportanceOf(NotificationManager.IMPORTANCE_MIN))
        assertEquals(NotificationImportance.LOW, notificationImportanceOf(NotificationManager.IMPORTANCE_LOW))
        assertEquals(
            NotificationImportance.DEFAULT,
            notificationImportanceOf(NotificationManager.IMPORTANCE_DEFAULT),
        )
        assertEquals(NotificationImportance.HIGH, notificationImportanceOf(NotificationManager.IMPORTANCE_HIGH))
        assertEquals(NotificationImportance.MAX, notificationImportanceOf(NotificationManager.IMPORTANCE_MAX))
        assertEquals(NotificationImportance.MAX, notificationImportanceOf(NotificationManager.IMPORTANCE_MAX + 1))
    }

    @Test
    fun `a private profile the index knows nothing about never resolves its label`() {
        val facts = null
        assertTrue(facts.skipLabelLookup(ProfileKind.PRIVATE, AppIndexStatus.Ready))
    }

    @Test
    fun `missing facts do not block the label of a known kind of profile`() {
        val facts = null
        assertFalse(facts.skipLabelLookup(ProfileKind.PERSONAL, AppIndexStatus.Ready))
        assertFalse(facts.skipLabelLookup(ProfileKind.WORK, AppIndexStatus.Ready))
        assertFalse(facts.skipLabelLookup(ProfileKind.CLONE, AppIndexStatus.Ready))
    }
}

class NotificationIntentHandlerRegistrationTest {
    private fun handler() = object : NotificationIntentHandler {
        override fun fire(intent: PendingIntent): Boolean = true
        override fun cancel(key: String) = Unit
        override fun cancelAll(keys: List<String>) = Unit

        override fun fireReply(reply: IncomingReplyAction, text: String): Boolean = false

        override fun active(key: String): Notification? = null

        override fun conversationIcon(key: String): Drawable? = null

        override fun snooze(key: String, durationMillis: Long) = Unit
    }

    @Test
    fun `unregistering a stale handler keeps the newer registration`() {
        val registration = NotificationIntentHandlerRegistration()
        val stale = handler()
        val current = handler()
        registration.register(stale)
        registration.register(current)
        registration.unregister(stale)
        assertSame(current, registration.current())
        registration.unregister(current)
        assertNull(registration.current())
    }
}

class NotificationAppKeyTest {
    @Test
    fun `toString never carries the package name`() {
        val key = NotificationAppKey(packageName = "example.private.app", profileSerial = 42)
        assertFalse(key.toString().contains("example.private.app"))
        assertTrue(key.toString().contains("42"))
    }
}

class PackageManagerInstallSourceTest {
    @Test
    fun `a local or downloaded file is outside the store even when an installer is named`() {
        assertTrue(
            isOutsideStoreSource(
                PackageInstaller.PACKAGE_SOURCE_LOCAL_FILE,
                installingPackageName = "com.android.packageinstaller",
                initiatingPackageName = "example.files",
            ),
        )
        assertTrue(
            isOutsideStoreSource(
                PackageInstaller.PACKAGE_SOURCE_DOWNLOADED_FILE,
                installingPackageName = "com.android.packageinstaller",
                initiatingPackageName = "example.browser",
            ),
        )
    }

    @Test
    fun `a store install is not outside the store`() {
        assertFalse(
            isOutsideStoreSource(
                PackageInstaller.PACKAGE_SOURCE_STORE,
                installingPackageName = null,
                initiatingPackageName = null,
            ),
        )
    }

    @Test
    fun `an unspecified source falls back to the installer names`() {
        assertTrue(
            isOutsideStoreSource(
                PackageInstaller.PACKAGE_SOURCE_UNSPECIFIED,
                installingPackageName = null,
                initiatingPackageName = null,
            ),
        )
        assertFalse(
            isOutsideStoreSource(
                PackageInstaller.PACKAGE_SOURCE_UNSPECIFIED,
                installingPackageName = "example.store",
                initiatingPackageName = null,
            ),
        )
    }
}
