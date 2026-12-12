package dev.sebesta.dastlauncher.feature.search.data

import android.app.Application
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.ApplicationInfo
import android.content.pm.ResolveInfo
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.feature.search.model.StoreApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class MarketStoreSearchTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val search = MarketStoreSearch(app)

    private fun install(vararg packages: String) {
        packages.forEach { name ->
            val info = ResolveInfo().apply {
                activityInfo = ActivityInfo().apply {
                    packageName = name
                    this.name = "Search"
                    applicationInfo = ApplicationInfo().apply { packageName = name }
                }
                nonLocalizedLabel = "Store $name"
            }
            listOf("", "maps").forEach {
                shadowOf(app.packageManager).addResolveInfoForIntent(marketSearchIntent(it), info)
            }
        }
    }

    @Test
    fun `the intent is market search with the query encoded`() {
        val intent = marketSearchIntent("a b&c é")
        assertEquals(Intent.ACTION_VIEW, intent.action)
        assertEquals("market://search?q=a%20b%26c%20%C3%A9", intent.dataString)
    }

    @Test
    fun `no store resolves to nothing`() {
        assertNull(search.find())
    }

    @Test
    fun `one store is named and several are not`() {
        install("com.one")
        assertEquals(StoreApp("Store com.one"), search.find())
        install("com.two")
        assertEquals(StoreApp(null), search.find())
    }

    @Test
    fun `opening starts the market intent and reports a missing store`() {
        shadowOf(app).checkActivities(true)
        assertFalse(search.open("maps"))
        install("com.one")
        assertTrue(search.open("maps"))
        assertEquals("market://search?q=maps", shadowOf(app).nextStartedActivity.dataString)
    }
}
