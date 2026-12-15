package dev.sebesta.dastlauncher.feature.settings.backup

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.data.backup.BackupCodec
import dev.sebesta.dastlauncher.data.backup.BackupReady
import dev.sebesta.dastlauncher.data.backup.BackupSection
import dev.sebesta.dastlauncher.data.backup.ImportSummary
import dev.sebesta.dastlauncher.data.widgets.WidgetProfileKind
import dev.sebesta.dastlauncher.data.widgets.WidgetProviderIdentity
import dev.sebesta.dastlauncher.data.widgets.WidgetSurface
import dev.sebesta.dastlauncher.feature.settings.backup.fakes.InMemoryWidgetPlacementStore
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacement
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import dev.sebesta.dastlauncher.data.backup.WidgetSurface as BackupWidgetSurface

/**
 * The widget stack fields of the backup bridge: export carries the stack membership, import restores it as one
 * shared outer position, and a stack that would keep fewer than two members dissolves (widgets spec rules 2.2, 27).
 */
@RunWith(RobolectricTestRunner::class)
class BackupWidgetStackBridgeTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun stackedPlacementsExportTheirStackMembership() = runTest {
        val fixture = BridgeFixture(context)
        fixture.arrangeLiveState()
        val first = WidgetPlacement(
            uuid = "stack-first",
            appWidgetId = null,
            provider = WidgetProviderIdentity("com.example.stack.first", ".First"),
            profileKind = WidgetProfileKind.Personal,
            profileSerial = null,
            surface = WidgetSurface.HomeInline,
            heightDp = 64,
            savedLabel = "Stack first",
            isPendingConfig = false,
            sortOrder = 4,
            stackId = "stack-1",
            stackOrder = 1,
        )
        fixture.widgets.save(first)
        fixture.widgets.save(
            first.copy(
                uuid = "stack-second",
                provider = WidgetProviderIdentity("com.example.stack.second", ".Second"),
                savedLabel = "Stack second",
                stackOrder = 0,
            ),
        )

        val request = fixture.exportSource().exportRequest(writtenOn)

        val stored = request.stored.widgets.associateBy { it.providerPackage }
        assertEquals("stack-1", stored.getValue("com.example.stack.first").layout.stackId)
        assertEquals(1, stored.getValue("com.example.stack.first").layout.stackOrder)
        assertEquals("stack-1", stored.getValue("com.example.stack.second").layout.stackId)
        assertEquals(0, stored.getValue("com.example.stack.second").layout.stackOrder)
        assertNull(stored.getValue("com.example.weather").layout.stackId)
        assertEquals(0, stored.getValue("com.example.weather").layout.stackOrder)
        val document = BackupCodec.export(request)
        val written = document.layout.widgets.associateBy { it.providerPackage }
        assertEquals("stack-1", written.getValue("com.example.stack.first").layout.stackId)
        assertEquals(1, written.getValue("com.example.stack.first").layout.stackOrder)
        assertEquals("stack-1", written.getValue("com.example.stack.second").layout.stackId)
        assertEquals(0, written.getValue("com.example.stack.second").layout.stackOrder)
    }

    @Test
    fun restoredStacksKeepPageOrderAndSingletonStacksDissolve() = runTest {
        val fixture = BridgeFixture(context)
        fixture.arrangeLiveState()
        val widgets = listOf(
            backupWidget("second", BackupWidgetSurface.HOME_INLINE, sortOrder = 0, stackId = "stack-1", stackOrder = 1),
            backupWidget("first", BackupWidgetSurface.HOME_INLINE, sortOrder = 0, stackId = "stack-1", stackOrder = 0),
            backupWidget("lonely", BackupWidgetSurface.HOME_INLINE, sortOrder = 1, stackId = "stack-2", stackOrder = 0),
            backupWidget("plain", BackupWidgetSurface.HOME_INLINE, sortOrder = 2),
        )
        val base = plannedRestore()

        fixture.applier().apply(base.copy(extras = base.extras.copy(widgets = widgets)))

        val saved = fixture.widgets.placementsState.value.associateBy { it.savedLabel }
        val stack = fixture.widgets.stacksState.value.single()
        val first = saved.getValue("first")
        val second = saved.getValue("second")
        assertEquals(listOf(first.uuid, second.uuid), stack.memberUuids)
        assertEquals(WidgetSurface.HomeInline, stack.surface)
        assertEquals(0, stack.selectedPage)
        assertEquals(stack.id, first.stackId)
        assertEquals(stack.id, second.stackId)
        assertEquals(0, first.stackOrder)
        assertEquals(1, second.stackOrder)
        assertEquals(first.sortOrder, second.sortOrder)
        assertEquals(0, first.sortOrder)
        val lonely = saved.getValue("lonely")
        assertNull(lonely.stackId)
        assertEquals(0, lonely.stackOrder)
        assertEquals(1, lonely.sortOrder)
        val plain = saved.getValue("plain")
        assertNull(plain.stackId)
        assertEquals(0, plain.stackOrder)
        assertEquals(2, plain.sortOrder)
    }

    @Test
    fun aStackedHomeWidgetsExportComesBackAsTheSameStack() = runTest {
        val source = BridgeFixture(context)
        source.arrangeLiveState()
        source.widgets.save(
            WidgetPlacement(
                uuid = "stack-first",
                appWidgetId = null,
                provider = WidgetProviderIdentity("com.example.mail", ".MailWidget"),
                profileKind = WidgetProfileKind.Personal,
                profileSerial = null,
                surface = WidgetSurface.HomeInline,
                heightDp = 64,
                savedLabel = "Stack first",
                isPendingConfig = false,
                sortOrder = 0,
            ),
        )
        source.widgets.save(
            WidgetPlacement(
                uuid = "stack-second",
                appWidgetId = null,
                provider = WidgetProviderIdentity("com.example.camera", ".CameraWidget"),
                profileKind = WidgetProfileKind.Personal,
                profileSerial = null,
                surface = WidgetSurface.HomeInline,
                heightDp = 64,
                savedLabel = "Stack second",
                isPendingConfig = false,
                sortOrder = 0,
            ),
        )
        checkNotNull(source.widgets.createStack(listOf("stack-second", "stack-first")))

        val document = BackupCodec.export(source.exportSource().exportRequest(writtenOn))
        val written = document.layout.widgets
            .filter { it.layout.stackId != null }
            .sortedBy { it.layout.stackOrder }
        assertEquals(listOf("com.example.camera", "com.example.mail"), written.map { it.providerPackage })
        assertEquals(listOf(0, 1), written.map { it.layout.stackOrder })
        assertEquals(1, written.mapNotNull { it.layout.stackId }.distinct().size)

        val target = BridgeFixture(context, InMemoryWidgetPlacementStore())
        val ready = BackupCodec.parse(BackupCodec.serialise(document).encodeToByteArray())
        assertTrue(ready is BackupReady)
        val request = target.importSource()
            .importRequest(ready as BackupReady, selected = BackupSection.entries.toSet())
        val summary = BackupCodec.planImport(request)
        assertTrue(summary is ImportSummary)

        target.applier().apply((summary as ImportSummary).plan)

        val restored = target.widgets.stacksState.value.single()
        val members = restored.memberUuids.map { uuid -> checkNotNull(target.widgets.get(uuid)) }
        assertEquals(
            listOf("com.example.camera", "com.example.mail"),
            members.map { it.provider.packageName },
        )
        assertEquals(listOf(0, 1), members.map { it.stackOrder })
        assertEquals(restored.id, members.first().stackId)
        assertEquals(0, restored.selectedPage)
        assertEquals(WidgetSurface.HomeInline, restored.surface)
        assertEquals(2, target.widgets.placementsState.value.count { it.stackId == restored.id })
    }
}
