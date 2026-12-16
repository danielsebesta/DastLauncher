package dev.sebesta.dastlauncher.data.notifications

import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class NotificationAccessPagesTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun theAccessPageNamesTheListenerAsTheFlattenedStringSettingsReads() {
        val intent = NotificationAccessPages.access(context)

        assertEquals(Settings.ACTION_NOTIFICATION_LISTENER_DETAIL_SETTINGS, intent.action)
        val named = intent.getStringExtra(Settings.EXTRA_NOTIFICATION_LISTENER_COMPONENT_NAME)
        assertEquals(NotificationAccessPages.component(context), ComponentName.unflattenFromString(named.orEmpty()))
    }
}
