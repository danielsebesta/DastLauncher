package dev.sebesta.dastlauncher.feature.home.returning

import android.app.Activity
import android.content.Intent
import android.net.Uri
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class GestureProviderTest {
    private fun sent(launch: Intent, intent: Intent = launch) =
        GestureProvider(Robolectric.buildActivity(Activity::class.java, launch).setup().get()).sent(intent)

    @Test
    fun `an unknown sender is not the gesture provider`() {
        assertFalse(sent(Intent(Intent.ACTION_MAIN)))
    }

    @Test
    fun `a sender that only claims to be the gesture provider is refused`() {
        val claimed = Uri.parse("android-app://com.android.launcher3")

        assertFalse(sent(Intent().putExtra(Intent.EXTRA_REFERRER, claimed)))
        assertFalse(sent(Intent().putExtra(Intent.EXTRA_REFERRER_NAME, claimed.toString())))
        assertFalse(sent(Intent().putExtra(Intent.EXTRA_REFERRER, claimed), Intent(Intent.ACTION_MAIN)))
    }
}
