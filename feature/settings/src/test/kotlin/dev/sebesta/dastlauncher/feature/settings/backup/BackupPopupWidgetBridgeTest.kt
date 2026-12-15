package dev.sebesta.dastlauncher.feature.settings.backup

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.data.backup.BackupCodec
import dev.sebesta.dastlauncher.data.widgets.WidgetProfileKind
import dev.sebesta.dastlauncher.data.widgets.WidgetProviderIdentity
import dev.sebesta.dastlauncher.data.widgets.WidgetSurface
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacement
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import dev.sebesta.dastlauncher.data.backup.WidgetSurface as BackupWidgetSurface

/**
 * The popup owner of the backup bridge: export carries the host app key of a placement inside an app or folder
 * popup, import restores it, and a file without the field (every backup written before popup widgets) reads as a
 * home placement (parity W7 and W8).
 */
@RunWith(RobolectricTestRunner::class)
class BackupPopupWidgetBridgeTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun popupPlacementsExportTheirHostAppKey() = runTest {
        val fixture = BridgeFixture(context)
        fixture.arrangeLiveState()
        fixture.widgets.save(
            WidgetPlacement(
                uuid = "popup-mail",
                appWidgetId = null,
                provider = WidgetProviderIdentity("com.example.popup", ".PopupWidget"),
                profileKind = WidgetProfileKind.Personal,
                profileSerial = null,
                surface = WidgetSurface.AppSheet,
                heightDp = 64,
                savedLabel = "Popup widget",
                isPendingConfig = false,
                hostAppKey = "app:com.example.mail:0",
            ),
        )

        val request = fixture.exportSource().exportRequest(writtenOn)

        val stored = request.stored.widgets.single { it.layout.hostAppKey != null }
        assertEquals("app:com.example.mail:0", stored.layout.hostAppKey)
        val document = BackupCodec.export(request)
        val written = document.layout.widgets.single { it.layout.hostAppKey != null }
        assertEquals("app:com.example.mail:0", written.layout.hostAppKey)
        assertEquals(BackupWidgetSurface.APP_SHEET, written.layout.surface)
    }

    @Test
    fun restoredPopupPlacementsKeepTheirOwner() = runTest {
        val fixture = BridgeFixture(context)
        fixture.arrangeLiveState()
        val widgets = listOf(
            backupWidget(
                "mail-popup",
                BackupWidgetSurface.APP_SHEET,
                sortOrder = 0,
                hostAppKey = "app:com.example.mail:0",
            ),
            backupWidget(
                "folder-popup",
                BackupWidgetSurface.APP_SHEET,
                sortOrder = 1,
                hostAppKey = "folder:7",
            ),
            backupWidget("home", BackupWidgetSurface.HOME_INLINE, sortOrder = 2),
        )
        val base = plannedRestore()

        fixture.applier().apply(base.copy(extras = base.extras.copy(widgets = widgets)))

        val saved = fixture.widgets.placementsState.value.associateBy { it.savedLabel }
        assertEquals("app:com.example.mail:0", saved.getValue("mail-popup").hostAppKey)
        assertEquals(WidgetSurface.AppSheet, saved.getValue("mail-popup").surface)
        assertEquals("folder:7", saved.getValue("folder-popup").hostAppKey)
        assertNull(saved.getValue("home").hostAppKey)
    }

    @Test
    fun aFileWithoutAnOwnerAndAHostKeyOffTheAppSheetReadAsHome() = runTest {
        val fixture = BridgeFixture(context)
        fixture.arrangeLiveState()
        val widgets = listOf(
            backupWidget("plain", BackupWidgetSurface.HOME_INLINE, sortOrder = 0),
            backupWidget(
                "stray",
                BackupWidgetSurface.WIDGET_PAGE,
                sortOrder = 1,
                hostAppKey = "app:com.example.mail:0",
            ),
        )
        val base = plannedRestore()

        fixture.applier().apply(base.copy(extras = base.extras.copy(widgets = widgets)))

        val saved = fixture.widgets.placementsState.value.associateBy { it.savedLabel }
        assertNull(saved.getValue("plain").hostAppKey)
        assertNull(saved.getValue("stray").hostAppKey)
        assertEquals(WidgetSurface.WidgetPage, saved.getValue("stray").surface)
    }
}
