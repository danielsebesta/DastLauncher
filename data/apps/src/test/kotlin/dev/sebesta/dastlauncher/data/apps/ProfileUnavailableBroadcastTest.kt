package dev.sebesta.dastlauncher.data.apps

import android.content.Context
import android.content.Intent
import android.os.UserManager
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * App index spec rule 53: the system lock, including the one it sends on screen-off, arrives as
 * [Intent.ACTION_PROFILE_UNAVAILABLE]. The index drops private entries on that event.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ProfileUnavailableBroadcastTest {
    @Test
    fun `the screen off lock broadcast is profile unavailable`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val userManager = checkNotNull(context.getSystemService(UserManager::class.java))

        val event = platformEventOf(Intent(Intent.ACTION_PROFILE_UNAVAILABLE), userManager)

        assertEquals(PlatformEvent.ProfileUnavailable(null), event)
    }
}
