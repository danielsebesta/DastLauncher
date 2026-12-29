package dev.sebesta.dastlauncher.feature.search.data

import android.app.Application
import android.app.SearchManager
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.ResolveInfo
import androidx.core.net.toUri
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.data.search.typed.TypedAction
import dev.sebesta.dastlauncher.data.search.typed.TypedValue
import dev.sebesta.dastlauncher.feature.search.model.ActionChip
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class IntentChipRunnerTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val runner = IntentChipRunner(app)

    private val google = ActionChip.Web("google", "Google", "a b", "https://www.google.com/search?q=a%20b")
    private val system = ActionChip.Web("system", "System web search", "a b", null)

    private fun handle(intent: Intent) {
        val info = ResolveInfo().apply {
            activityInfo = ActivityInfo().apply {
                packageName = "com.browser"
                name = "Main"
            }
        }
        shadowOf(app.packageManager).addResolveInfoForIntent(intent, info)
    }

    private fun view(url: String) = Intent(Intent.ACTION_VIEW, url.toUri()).addCategory(Intent.CATEGORY_BROWSABLE)

    @Test
    fun `phone actions open a dialler and a message composer with the same number`() {
        val phone = TypedValue.PhoneNumber("+420 777 123 456")
        assertTrue(runner.run(ActionChip.Typed(TypedAction.Call, phone)))
        val dial = shadowOf(app).nextStartedActivity
        assertEquals(Intent.ACTION_DIAL, dial.action)
        assertEquals("tel", dial.data?.scheme)
        assertEquals("+420777123456", dial.data?.schemeSpecificPart)

        assertTrue(runner.run(ActionChip.Typed(TypedAction.Message, phone)))
        val message = shadowOf(app).nextStartedActivity
        assertEquals(Intent.ACTION_SENDTO, message.action)
        assertEquals("smsto", message.data?.scheme)
        assertEquals("+420777123456", message.data?.schemeSpecificPart)
    }

    @Test
    fun `an engine address opens in the browser`() {
        shadowOf(app).checkActivities(true)
        handle(view(google.url.orEmpty()))
        assertTrue(runner.run(google))
        assertEquals(google.url, shadowOf(app).nextStartedActivity.dataString)
    }

    @Test
    fun `the browser default engine uses the web search action with the text`() {
        shadowOf(app).checkActivities(true)
        handle(Intent(Intent.ACTION_WEB_SEARCH))
        assertTrue(runner.run(system))
        val started = shadowOf(app).nextStartedActivity
        assertEquals(Intent.ACTION_WEB_SEARCH, started.action)
        assertEquals("a b", started.getStringExtra(SearchManager.QUERY))
    }

    @Test
    fun `without a web search app the default engine address is opened`() {
        shadowOf(app).checkActivities(true)
        handle(view("https://duckduckgo.com/?q=a%20b"))
        assertTrue(runner.run(system))
        assertEquals("https://duckduckgo.com/?q=a%20b", shadowOf(app).nextStartedActivity.dataString)
    }

    @Test
    fun `with no app at all nothing opens`() {
        shadowOf(app).checkActivities(true)
        assertFalse(runner.run(google))
        assertFalse(runner.run(system))
        assertNull(shadowOf(app).nextStartedActivity)
    }
}
