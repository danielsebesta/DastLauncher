package dev.sebesta.dastlauncher.feature.widgets.pin

import android.appwidget.AppWidgetProviderInfo
import android.content.ComponentName
import android.content.Context
import android.os.Process
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.data.shortcuts.PinAccept
import dev.sebesta.dastlauncher.data.shortcuts.PinProfileKind
import dev.sebesta.dastlauncher.data.shortcuts.PinRequestKind
import dev.sebesta.dastlauncher.data.widgets.WidgetPinDestination
import dev.sebesta.dastlauncher.data.widgets.WidgetSurface
import dev.sebesta.dastlauncher.feature.widgets.FakeWidgetHostGateway
import dev.sebesta.dastlauncher.feature.widgets.FakeWidgetProfiles
import dev.sebesta.dastlauncher.feature.widgets.data.RoomWidgetPlacementStore
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetDatabase
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacementStore
import dev.sebesta.dastlauncher.feature.widgets.inMemoryDatabase
import dev.sebesta.dastlauncher.feature.widgets.placement
import dev.sebesta.dastlauncher.feature.widgets.providerInfo
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** A widget another app asked to pin: what accepting, refusing and configuring it does to the host and the store. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PlatformPinnedWidgetRequestTest {
    private lateinit var database: WidgetDatabase
    private lateinit var store: WidgetPlacementStore
    private val host = FakeWidgetHostGateway()
    private val acceptor = FakeWidgetPinAcceptor()
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val configureScreen = ComponentName("dev.example", "dev.example.Configure")

    @Before
    fun setUp() {
        database = inMemoryDatabase()
        store = RoomWidgetPlacementStore(database)
    }

    @After
    fun tearDown() = database.close()

    @Test
    fun `it reports the widget it carries`() {
        val request = request()

        assertEquals(PinRequestKind.AppWidget, request.kind)
        assertEquals("dev.example", request.packageName)
        assertEquals("dev.example.Widget", request.itemId)
        assertEquals(PinProfileKind.Personal, request.profileKind)
    }

    @Test
    fun `a lapsed request is not valid`() {
        acceptor.valid = false

        assertFalse(request().isValid())
    }

    @Test
    fun `a widget that needs no setup is placed at once`() = runTest {
        val accept = request().accept(WidgetPinDestination.HomeInline)

        assertEquals(PinAccept.Accepted, accept)
        val row = store.list().single()
        assertFalse(row.isPendingConfig)
        assertEquals(WidgetSurface.HomeInline, row.surface)
        assertEquals(setOf(row.appWidgetId), host.getAppWidgetIds())
        assertEquals(row.appWidgetId, acceptor.acceptedWith)
    }

    @Test
    fun `a widget that needs setup is saved pending and waits for its configure screen`() = runTest {
        val request = request(providerInfo(configure = configureScreen))
        val accept = request.accept(WidgetPinDestination.HomeInline)

        assertEquals(PinAccept.Configure(checkNotNull(acceptor.acceptedWith)), accept)
        assertTrue(store.list().single().isPendingConfig)
        assertTrue(request.finishConfigure(configured = true))
        assertFalse(store.list().single().isPendingConfig)
    }

    @Test
    fun `a cancelled configure screen places nothing and frees the id`() = runTest {
        val request = request(providerInfo(configure = configureScreen))
        request.accept(WidgetPinDestination.HomeInline)

        assertFalse(request.finishConfigure(configured = false))

        assertTrue(store.list().isEmpty())
        assertTrue(host.getAppWidgetIds().isEmpty())
    }

    @Test
    fun `a refused accept frees the id and stores nothing`() = runTest {
        acceptor.acceptResult = false

        assertEquals(PinAccept.Refused, request().accept(WidgetPinDestination.HomeInline))

        assertTrue(store.list().isEmpty())
        assertTrue(host.getAppWidgetIds().isEmpty())
    }

    /** The widget page is refused on purpose (parity conflict 12), so nothing is allocated for it. */
    @Test
    fun `the refused widget page allocates nothing`() = runTest {
        assertEquals(PinAccept.Refused, request().accept(WidgetPinDestination.WidgetPage))

        assertNull(acceptor.acceptedWith)
        assertTrue(host.getAppWidgetIds().isEmpty())
        assertTrue(store.list().isEmpty())
    }

    @Test
    fun `a pinned widget joins the widget already on home instead of replacing it`() = runTest {
        host.hold(7)
        store.save(placement(uuid = "existing", appWidgetId = 7))
        store.commit("existing")

        request().accept(WidgetPinDestination.HomeInline)

        assertEquals(2, store.list().count { !it.isPendingConfig })
        assertEquals(setOf(7, acceptor.acceptedWith), host.getAppWidgetIds())
    }

    @Test
    fun `the first widget takes the home slot`() = runTest {
        request().accept(WidgetPinDestination.HomeInline)

        assertEquals(1, store.list().count { !it.isPendingConfig })
    }

    private fun request(info: AppWidgetProviderInfo = providerInfo()) = PlatformPinnedWidgetRequest(
        info = info,
        profile = Process.myUserHandle(),
        acceptor = acceptor,
        profiles = FakeWidgetProfiles(),
        host = host,
        store = store,
        context = context,
    )
}

internal class FakeWidgetPinAcceptor : WidgetPinAcceptor {
    var valid = true
    var acceptResult = true
    var acceptedWith: Int? = null
        private set

    override fun isValid(): Boolean = valid

    override fun accept(appWidgetId: Int): Boolean {
        acceptedWith = appWidgetId
        return acceptResult
    }
}
