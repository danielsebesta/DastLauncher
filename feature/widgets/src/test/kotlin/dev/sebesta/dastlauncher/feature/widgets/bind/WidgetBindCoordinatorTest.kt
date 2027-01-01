package dev.sebesta.dastlauncher.feature.widgets.bind

import android.app.Activity
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetProviderInfo
import android.content.ComponentName
import android.os.Bundle
import android.os.Process
import android.os.UserHandle
import dev.sebesta.dastlauncher.data.widgets.WidgetProfileKind
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetCommit
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacement
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacementStore
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetStackRecord
import dev.sebesta.dastlauncher.feature.widgets.host.WidgetHostGateway
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class WidgetBindCoordinatorTest {
    @Test
    fun `private space selection is refused before allocating or saving`() = runTest {
        val host = FakeHost()
        val store = FakeStore()
        val coordinator = coordinator(host, store, kind = WidgetProfileKind.PrivateSpace)

        val step = coordinator.begin(selection(), widthDp = 300)

        assertEquals(WidgetBindStep.Cancelled(CancelReason.BindDenied), step)
        assertEquals(0, host.allocations)
        assertTrue(store.rows.isEmpty())
    }

    @Test
    fun `bind failure discards the pending row and frees the id`() = runTest {
        val host = FakeHost()
        val store = FakeStore()
        val coordinator = coordinator(
            host = host,
            store = store,
            kind = WidgetProfileKind.Personal,
            manager = FakeManager(bindError = SecurityException("profile gone")),
        )

        val step = coordinator.begin(selection(), widthDp = 300)

        assertEquals(WidgetBindStep.Cancelled(CancelReason.BindDenied), step)
        assertTrue(store.rows.isEmpty())
        assertEquals(listOf(FakeHost.APP_WIDGET_ID), host.deletedIds)
    }

    @Test
    fun `allocate failure is a cancellation, not a crash`() = runTest {
        val coordinator = coordinator(
            host = FakeHost(allocateError = IllegalStateException("host gone")),
            store = FakeStore(),
            kind = WidgetProfileKind.Personal,
        )

        val step = coordinator.begin(selection(), widthDp = 300)

        assertEquals(WidgetBindStep.Cancelled(CancelReason.BindDenied), step)
    }

    private fun coordinator(
        host: FakeHost,
        store: FakeStore,
        kind: WidgetProfileKind,
        manager: FakeManager = FakeManager(),
    ) = WidgetBindCoordinator(
        host = host,
        manager = manager,
        store = store,
        profiles = object : WidgetProfiles {
            override fun hostable(): List<UserHandle> = listOf(Process.myUserHandle())
            override fun kindOf(profile: UserHandle): WidgetProfileKind = kind
            override fun serialOf(profile: UserHandle): Long = 0L
        },
    )

    private fun selection(): ProviderSelection {
        val info = AppWidgetProviderInfo().apply {
            provider = ComponentName("com.example", "com.example.Widget")
        }
        return ProviderSelection(info, Process.myUserHandle(), label = "Example", heightDp = 100)
    }

    private class FakeHost(
        private val allocateError: RuntimeException? = null,
    ) : WidgetHostGateway {
        override val providerChanges = MutableStateFlow(0)
        var allocations = 0
        val deletedIds = mutableListOf<Int>()

        override fun startListening() = Unit
        override fun stopListening() = Unit
        override fun allocateAppWidgetId(): Int {
            allocations++
            allocateError?.let { throw it }
            return APP_WIDGET_ID
        }
        override fun deleteAppWidgetId(appWidgetId: Int) {
            deletedIds += appWidgetId
        }
        override fun getAppWidgetIds(): Set<Int> = setOf(APP_WIDGET_ID)
        override fun createView(appWidgetId: Int, info: AppWidgetProviderInfo): AppWidgetHostView =
            throw UnsupportedOperationException()
        override fun startConfigureActivity(
            activity: Activity,
            appWidgetId: Int,
            requestCode: Int,
            options: Bundle?,
        ) = Unit

        companion object {
            const val APP_WIDGET_ID = 42
        }
    }

    private class FakeManager(
        private val bindError: RuntimeException? = null,
    ) : WidgetManagerGateway {
        override fun getInstalledProvidersForProfile(
            profile: UserHandle,
        ): List<AppWidgetProviderInfo> = emptyList()

        override fun getAppWidgetInfo(appWidgetId: Int): AppWidgetProviderInfo? = null

        override fun bindAppWidgetIdIfAllowed(
            appWidgetId: Int,
            profile: UserHandle,
            provider: ComponentName,
            options: Bundle?,
        ): Boolean {
            bindError?.let { throw it }
            return true
        }
    }

    private class FakeStore : WidgetPlacementStore {
        val rows = mutableMapOf<String, WidgetPlacement>()

        override fun observeHomeInline(): Flow<WidgetPlacement?> = flowOf(null)
        override suspend fun list(): List<WidgetPlacement> = rows.values.toList()
        override suspend fun get(uuid: String): WidgetPlacement? = rows[uuid]
        override suspend fun save(placement: WidgetPlacement) {
            rows[placement.uuid] = placement
        }
        override suspend fun commit(uuid: String): WidgetCommit? = null
        override suspend fun resize(uuid: String, heightDp: Int) = Unit
        override suspend fun delete(uuid: String) {
            rows.remove(uuid)
        }

        override fun observePopupWidgets(): Flow<List<WidgetPlacement>> = flowOf(emptyList())

        override suspend fun setFullWidth(uuid: String, fullWidth: Boolean) = Unit

        override suspend fun setFillsScreen(uuid: String, fillsScreen: Boolean) = Unit

        override suspend fun setReplacesClock(uuid: String, replacesClock: Boolean) = Unit

        override suspend fun moveOrder(uuid: String, delta: Int) = Unit

        override fun observeStacks(): Flow<List<WidgetStackRecord>> = flowOf(emptyList())

        override suspend fun stacks(): List<WidgetStackRecord> = emptyList()

        override suspend fun stackTogether(anchorUuid: String, uuid: String): Boolean = false

        override suspend fun moveInStack(uuid: String, delta: Int): Boolean = false

        override suspend fun removeFromStack(uuid: String): Boolean = false

        override suspend fun selectStackPage(stackId: String, page: Int) = Unit

        override suspend fun createStack(memberUuids: List<String>, activeIndex: Int): String? = null
    }
}
