package dev.sebesta.dastlauncher.data.apps

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class InstalledBrowsersTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val browsers = InstalledBrowsers(context)

    @Test
    fun `an app that opens any web page is a browser`() {
        install("dev.example.browser", webFilter())

        assertTrue(browsers.mayInclude("dev.example.browser"))
    }

    @Test
    fun `an app that opens only its own links is not a browser`() {
        install("dev.example.shop", webFilter().apply { addDataAuthority("shop.example", null) })

        assertFalse(browsers.mayInclude("dev.example.shop"))
    }

    @Test
    fun `an app that only another profile has may be a browser`() {
        assertTrue(browsers.mayInclude("dev.example.work"))
    }

    private fun webFilter() = IntentFilter(Intent.ACTION_VIEW).apply {
        addCategory(Intent.CATEGORY_BROWSABLE)
        addCategory(Intent.CATEGORY_DEFAULT)
        addDataScheme("http")
    }

    private fun install(packageName: String, filter: IntentFilter) {
        val activity = ComponentName(packageName, "$packageName.Main")
        shadowOf(context.packageManager).run {
            addActivityIfNotPresent(activity)
            addIntentFilterForActivity(activity, filter)
        }
    }
}
