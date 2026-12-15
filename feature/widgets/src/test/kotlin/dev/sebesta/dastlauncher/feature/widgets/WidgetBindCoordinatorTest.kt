package dev.sebesta.dastlauncher.feature.widgets

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.ComponentName
import dev.sebesta.dastlauncher.data.widgets.PopupWidgetOwner
import dev.sebesta.dastlauncher.data.widgets.WidgetSurface
import dev.sebesta.dastlauncher.feature.widgets.bind.CancelReason
import dev.sebesta.dastlauncher.feature.widgets.bind.PlacedWidgetActions
import dev.sebesta.dastlauncher.feature.widgets.bind.WidgetBindCoordinator
import dev.sebesta.dastlauncher.feature.widgets.bind.WidgetBindStep
import dev.sebesta.dastlauncher.feature.widgets.data.RoomWidgetPlacementStore
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetDatabase
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacementStore
import kotlinx.coroutines.flow.first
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

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class WidgetBindCoordinatorTest {
    private lateinit var database: WidgetDatabase
    private lateinit var store: WidgetPlacementStore
    private val host = FakeWidgetHostGateway()
    private val manager = FakeWidgetManagerGateway()
    private lateinit var coordinator: WidgetBindCoordinator
    private val configure = ComponentName("dev.example", "dev.example.Configure")

    @Before
    fun setUp() {
        database = inMemoryDatabase()
        store = RoomWidgetPlacementStore(database)
        coordinator = coordinator()
    }

    @After
    fun tearDown() = database.close()

    private fun coordinator() = WidgetBindCoordinator(host, manager, store, FakeWidgetProfiles())

    private val actions get() = PlacedWidgetActions(manager, store)

    @Test
    fun `a widget the app may bind and that needs no setup is placed at once`() = runTest {
        val step = coordinator.begin(selection(), widthDp = 360)

        val placed = (step as WidgetBindStep.Placed).commit.placed
        assertFalse(placed.isPendingConfig)
        assertEquals(setOf(placed.appWidgetId), host.getAppWidgetIds())
        assertEquals(placed, store.list().single())
        val options = checkNotNull(manager.boundOptions.single())
        assertEquals(120, options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT))
        assertEquals(360, options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH))
    }

    @Test
    fun `without consent the system bind screen opens for the allocated id and the provider`() = runTest {
        manager.bindAllowed = false

        val step = coordinator.begin(selection(), widthDp = 360) as WidgetBindStep.AskBindConsent

        assertEquals(AppWidgetManager.ACTION_APPWIDGET_BIND, step.intent.action)
        assertEquals(host.getAppWidgetIds().single(), step.intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, -1))
        assertEquals(
            ExampleProvider,
            step.intent.getParcelableExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, ComponentName::class.java),
        )
        assertTrue(step.intent.hasExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER_PROFILE))
        assertTrue(store.get(step.uuid)!!.isPendingConfig)
    }

    @Test
    fun `refusing consent frees the id and places nothing`() = runTest {
        manager.bindAllowed = false
        val ask = coordinator.begin(selection(), widthDp = 360) as WidgetBindStep.AskBindConsent

        val step = coordinator.onBindResult(ask.uuid, Activity.RESULT_CANCELED)

        assertEquals(WidgetBindStep.Cancelled(CancelReason.BindDenied), step)
        assertTrue(host.getAppWidgetIds().isEmpty())
        assertTrue(store.list().isEmpty())
    }

    @Test
    fun `allowing consent places a widget that needs no setup`() = runTest {
        manager.bindAllowed = false
        val ask = coordinator.begin(selection(), widthDp = 360) as WidgetBindStep.AskBindConsent
        manager.allowBind(host.getAppWidgetIds().single(), ExampleProvider)

        val step = coordinator.onBindResult(ask.uuid, Activity.RESULT_OK)

        assertTrue(step is WidgetBindStep.Placed)
        assertEquals(1, host.getAppWidgetIds().size)
    }

    @Test
    fun `a widget that needs setup waits for the configure screen`() = runTest {
        val info = providerInfo(configure = configure)
        manager.offer(info)

        val step = coordinator.begin(selection(info), widthDp = 360) as WidgetBindStep.Configure

        assertEquals(host.getAppWidgetIds().single(), step.appWidgetId)
        assertTrue(store.get(step.uuid)!!.isPendingConfig)
        assertNull(store.observeHomeInlineNow())
    }

    @Test
    fun `finishing the configure screen places the widget`() = runTest {
        val info = providerInfo(configure = configure)
        val step = coordinator.begin(selection(info), widthDp = 360) as WidgetBindStep.Configure

        val placed = coordinator.onConfigureResult(step.uuid, Activity.RESULT_OK) as WidgetBindStep.Placed

        assertEquals(step.appWidgetId, placed.commit.placed.appWidgetId)
        assertFalse(placed.commit.placed.isPendingConfig)
    }

    @Test
    fun `backing out of the configure screen frees the id and places nothing`() = runTest {
        val info = providerInfo(configure = configure)
        val step = coordinator.begin(selection(info), widthDp = 360) as WidgetBindStep.Configure

        val result = coordinator.onConfigureResult(step.uuid, Activity.RESULT_CANCELED)

        assertEquals(WidgetBindStep.Cancelled(CancelReason.ConfigureCancelled), result)
        assertTrue(host.getAppWidgetIds().isEmpty())
        assertTrue(store.list().isEmpty())
    }

    @Test
    fun `setup that the provider marks optional is skipped on android 12 and later`() = runTest {
        val info = providerInfo(
            configure = configure,
            features = AppWidgetProviderInfo.WIDGET_FEATURE_CONFIGURATION_OPTIONAL,
        )

        assertTrue(coordinator.begin(selection(info), widthDp = 360) is WidgetBindStep.Placed)
    }

    @Test
    fun `the configure result finishes the add in a new process from the saved row alone`() = runTest {
        val info = providerInfo(configure = configure)
        val step = coordinator.begin(selection(info), widthDp = 360) as WidgetBindStep.Configure

        val afterDeath = coordinator().onConfigureResult(step.uuid, Activity.RESULT_OK)

        assertTrue(afterDeath is WidgetBindStep.Placed)
        assertEquals(step.appWidgetId, store.list().single().appWidgetId)
    }

    @Test
    fun `the bind result finishes the add in a new process from the saved row alone`() = runTest {
        manager.bindAllowed = false
        val ask = coordinator.begin(selection(providerInfo(configure = configure)), widthDp = 360)
            as WidgetBindStep.AskBindConsent
        manager.offer(providerInfo(configure = configure))
        manager.allowBind(host.getAppWidgetIds().single(), ExampleProvider)

        val afterDeath = coordinator().onBindResult(ask.uuid, Activity.RESULT_OK)

        assertTrue(afterDeath is WidgetBindStep.Configure)
    }

    @Test
    fun `a result for a row the sweep already removed changes nothing`() = runTest {
        val step = coordinator.begin(selection(providerInfo(configure = configure)), widthDp = 360)
            as WidgetBindStep.Configure
        coordinator.sweepAbandoned()

        val late = coordinator.onConfigureResult(step.uuid, Activity.RESULT_OK)

        assertEquals(WidgetBindStep.Cancelled(CancelReason.Unknown), late)
        assertTrue(store.list().isEmpty())
        assertTrue(host.getAppWidgetIds().isEmpty())
    }

    @Test
    fun `a cold start frees what was left half added and keeps what is placed`() = runTest {
        coordinator.begin(selection(), widthDp = 360)
        val placedId = host.getAppWidgetIds().single()
        coordinator.begin(selection(providerInfo(configure = configure)), widthDp = 360)

        coordinator.sweepAbandoned()

        assertEquals(setOf(placedId), host.getAppWidgetIds())
        assertEquals(placedId, store.list().single().appWidgetId)
    }

    @Test
    fun `a second widget replaces the first once it is placed and not before`() = runTest {
        val first = (coordinator.begin(selection(), widthDp = 360) as WidgetBindStep.Placed).commit.placed
        val info = providerInfo(configure = configure)
        val pending = coordinator.begin(selection(info), widthDp = 360) as WidgetBindStep.Configure
        assertEquals(setOf(first.appWidgetId, pending.appWidgetId), host.getAppWidgetIds())

        coordinator.onConfigureResult(pending.uuid, Activity.RESULT_OK)

        assertEquals(setOf(pending.appWidgetId), host.getAppWidgetIds())
        assertEquals(pending.uuid, store.list().single().uuid)
    }

    @Test
    fun `cancelling a replacement keeps the widget that is there`() = runTest {
        val first = (coordinator.begin(selection(), widthDp = 360) as WidgetBindStep.Placed).commit.placed
        val pending = coordinator.begin(selection(providerInfo(configure = configure)), widthDp = 360)
            as WidgetBindStep.Configure

        coordinator.onConfigureResult(pending.uuid, Activity.RESULT_CANCELED)

        assertEquals(setOf(first.appWidgetId), host.getAppWidgetIds())
        assertEquals(first, store.list().single())
    }

    @Test
    fun `a popup add lands on the app sheet surface under its owner`() = runTest {
        val owner = PopupWidgetOwner.App("dev.example", 0L)

        val step = coordinator.begin(selection(), widthDp = 360, owner = owner)

        val placed = (step as WidgetBindStep.Placed).commit.placed
        assertEquals(WidgetSurface.AppSheet, placed.surface)
        assertEquals(owner.key, placed.hostAppKey)
        assertTrue(store.observePopupWidgets().first().any { it.uuid == placed.uuid })
        assertTrue(store.observeHomeInlineList().first().isEmpty())
    }

    @Test
    fun `a second popup widget for the same owner replaces the first`() = runTest {
        val owner = PopupWidgetOwner.Folder(7L)
        coordinator.begin(selection(), widthDp = 360, owner = owner) as WidgetBindStep.Placed
        val secondInfo = providerInfo(ComponentName("dev.example", "dev.example.Other"))
        manager.offer(secondInfo)

        val second = (coordinator.begin(selection(secondInfo), widthDp = 360, owner = owner) as WidgetBindStep.Placed)
            .commit.placed

        assertEquals(listOf(second.uuid), store.observePopupWidgets().first().map { it.uuid })
        assertEquals(setOf(second.appWidgetId), host.getAppWidgetIds())
    }

    @Test
    fun `removing the widget frees its id`() = runTest {
        val placed = (coordinator.begin(selection(), widthDp = 360) as WidgetBindStep.Placed).commit.placed

        coordinator.remove(placed.uuid)

        assertTrue(host.getAppWidgetIds().isEmpty())
        assertTrue(store.list().isEmpty())
    }

    @Test
    fun `resizing clamps the height to the provider bounds and persists it`() = runTest {
        val info = providerInfo(
            resizeMode = AppWidgetProviderInfo.RESIZE_BOTH,
            minResizeHeight = RESIZED_MIN_DP,
            maxResizeHeight = RESIZED_MAX_DP,
        )
        manager.offer(info)
        val placed = (coordinator.begin(selection(info), widthDp = 360) as WidgetBindStep.Placed).commit.placed

        val resized = actions.resizeHeight(placed.uuid, TOO_TALL_DP, WINDOW_HEIGHT_DP, DENSITY)

        assertEquals(RESIZED_MAX_DP, resized)
        assertEquals(RESIZED_MAX_DP, store.get(placed.uuid)?.heightDp)
    }

    @Test
    fun `a provider with a fixed height cannot be resized`() = runTest {
        val info = providerInfo(resizeMode = AppWidgetProviderInfo.RESIZE_NONE)
        manager.offer(info)
        val placed = (coordinator.begin(selection(info), widthDp = 360) as WidgetBindStep.Placed).commit.placed

        val resized = actions.resizeHeight(placed.uuid, TOO_TALL_DP, WINDOW_HEIGHT_DP, DENSITY)

        assertNull(resized)
        assertEquals(120, store.get(placed.uuid)?.heightDp)
    }

    @Test
    fun `reconfigure opens the configure screen for the placed widget`() = runTest {
        val info = providerInfo(configure = configure)
        manager.offer(info)
        val placed = (coordinator.begin(selection(info), widthDp = 360) as WidgetBindStep.Configure)
        coordinator.onConfigureResult(placed.uuid, Activity.RESULT_OK)

        val step = actions.beginReconfigure(placed.uuid)

        assertEquals(WidgetBindStep.Reconfigure(placed.uuid, placed.appWidgetId), step)
    }

    @Test
    fun `a provider without a configure screen has nothing to reconfigure`() = runTest {
        val placed = (coordinator.begin(selection(), widthDp = 360) as WidgetBindStep.Placed).commit.placed

        assertNull(actions.beginReconfigure(placed.uuid))
    }

    @Test
    fun `finishing reconfigure keeps the same binding`() = runTest {
        val info = providerInfo(configure = configure)
        manager.offer(info)
        val pending = coordinator.begin(selection(info), widthDp = 360) as WidgetBindStep.Configure
        coordinator.onConfigureResult(pending.uuid, Activity.RESULT_OK)

        val applied = actions.onReconfigureResult(pending.uuid, Activity.RESULT_OK)

        assertTrue(applied)
        assertEquals(setOf(pending.appWidgetId), host.getAppWidgetIds())
        assertEquals(pending.uuid, store.list().single().uuid)
    }

    @Test
    fun `backing out of reconfigure keeps the placed widget`() = runTest {
        val info = providerInfo(configure = configure)
        manager.offer(info)
        val pending = coordinator.begin(selection(info), widthDp = 360) as WidgetBindStep.Configure
        coordinator.onConfigureResult(pending.uuid, Activity.RESULT_OK)

        val applied = actions.onReconfigureResult(pending.uuid, Activity.RESULT_CANCELED)

        assertFalse(applied)
        assertEquals(setOf(pending.appWidgetId), host.getAppWidgetIds())
        assertEquals(pending.uuid, store.list().single().uuid)
    }

    private suspend fun WidgetPlacementStore.observeHomeInlineNow() =
        list().firstOrNull { !it.isPendingConfig }

    private companion object {
        const val RESIZED_MIN_DP = 96
        const val RESIZED_MAX_DP = 200
        const val TOO_TALL_DP = 999
        const val WINDOW_HEIGHT_DP = 800
        const val DENSITY = 1f
    }
}
