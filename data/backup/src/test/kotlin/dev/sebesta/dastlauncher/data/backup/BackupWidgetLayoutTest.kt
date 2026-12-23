package dev.sebesta.dastlauncher.data.backup

import dev.sebesta.dastlauncher.data.backup.internal.standardWebSearch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class BackupWidgetLayoutTest {
    @Test
    fun severalWidgetsKeepTheirOrderAndFullWidthFlagThroughExportAndParse() {
        val stored = listOf(
            storedWidget("a", WidgetSurface.HOME_INLINE, sortOrder = 0, fullWidth = false),
            storedWidget("b", WidgetSurface.HOME_INLINE, sortOrder = 1, fullWidth = true),
            storedWidget("c", WidgetSurface.HOME_INLINE, sortOrder = 2, fullWidth = false),
            storedWidget("page", WidgetSurface.WIDGET_PAGE, sortOrder = 0, fullWidth = true),
        )

        val json = exportJson(BackupSettings(), stored)
        val ready = BackupCodec.parse(json.encodeToByteArray()) as BackupReady

        val read = ready.document.layout.widgets
        assertEquals(listOf("a", "b", "c", "page"), read.map { it.layout.savedLabel })
        assertEquals(listOf(0, 1, 2, 0), read.map { it.layout.sortOrder })
        assertEquals(listOf(false, true, false, true), read.map { it.layout.fullWidth })
        assertTrue(read.none { it.layout.fillsScreen })
        assertTrue(ready.invalidSections.isEmpty())
    }

    @Test
    fun fillsScreenRoundTripsAndAnOlderFileReadsAsNotFilling() {
        val json = exportJson(
            BackupSettings(),
            listOf(
                storedWidget(
                    "cover",
                    WidgetSurface.HOME_INLINE,
                    sortOrder = 0,
                    fullWidth = false,
                    fillsScreen = true,
                ),
            ),
        )
        val ready = BackupCodec.parse(json.encodeToByteArray()) as BackupReady
        assertTrue(ready.document.layout.widgets.single().layout.fillsScreen)

        val older = parseText(backupWithWidgets(widgetJson("plain"))) as BackupReady
        assertFalse(older.document.layout.widgets.single().layout.fillsScreen)
    }

    @Test
    fun replacesClockRoundTripsAndAnOlderFileReadsAsKeepingTheClock() {
        val json = exportJson(
            BackupSettings(),
            listOf(
                storedWidget(
                    "cover",
                    WidgetSurface.HOME_INLINE,
                    sortOrder = 0,
                    fullWidth = false,
                    replacesClock = true,
                ),
            ),
        )
        val ready = BackupCodec.parse(json.encodeToByteArray()) as BackupReady
        val layout = ready.document.layout.widgets.single().layout
        assertTrue(layout.replacesClock)
        assertFalse(layout.fillsScreen)

        val older = parseText(backupWithWidgets(widgetJson("plain"))) as BackupReady
        assertFalse(older.document.layout.widgets.single().layout.replacesClock)
    }

    @Test
    fun aFileSettingBothFlagsKeepsOnlyFillScreen() {
        val ready = parseText(
            backupWithWidgets(
                widgetJson("both", extra = ""","fillsScreen":true,"replacesClock":true""") + "," +
                    widgetJson("clock", extra = ""","replacesClock":true"""),
            ),
        ) as BackupReady

        val read = ready.document.layout.widgets
        assertTrue(read[0].layout.fillsScreen)
        assertFalse(read[0].layout.replacesClock)
        assertFalse(read[1].layout.fillsScreen)
        assertTrue(read[1].layout.replacesClock)
        assertTrue(ready.invalidSections.isEmpty())
    }

    @Test
    fun anOlderFileWithoutTheFlagAndOrderStillImportsInFileOrder() {
        val ready = parseText(
            backupWithWidgets(
                widgetJson("first") + "," + widgetJson("second") + "," + widgetJson("third"),
            ),
        ) as BackupReady

        val read = ready.document.layout.widgets
        assertEquals(listOf("first", "second", "third"), read.map { it.layout.savedLabel })
        assertTrue(read.none { it.layout.fullWidth })
        assertEquals(setOf(0), read.map { it.layout.sortOrder }.toSet())
        assertTrue(ready.invalidSections.isEmpty())
    }

    @Test
    fun unreadableFlagAndOrderFallBackToTheirDefaultsWithoutLosingTheWidget() {
        val ready = parseText(
            backupWithWidgets(
                widgetJson("odd", extra = ""","fullWidth":"yes","sortOrder":"x"""") + "," +
                    widgetJson("negative", extra = ""","fullWidth":true,"sortOrder":-4"""),
            ),
        ) as BackupReady

        val read = ready.document.layout.widgets
        assertEquals(listOf("odd", "negative"), read.map { it.layout.savedLabel })
        assertFalse(read[0].layout.fullWidth)
        assertEquals(0, read[0].layout.sortOrder)
        assertTrue(read[1].layout.fullWidth)
        assertEquals(0, read[1].layout.sortOrder)
        assertTrue(ready.invalidSections.isEmpty())
    }

    @Test
    fun theOriginalIconsRoundTripsBothWays() {
        listOf(true, false).forEach { enabled ->
            val json = exportJson(BackupSettings(flags = mapOf(SettingKey.ORIGINAL_ICONS to enabled)))
            val parsed = BackupCodec.parse(json.encodeToByteArray()) as BackupReady

            assertTrue(json.contains(""""original_icons": $enabled"""))
            assertEquals(enabled, parsed.document.settings.flags.getValue(SettingKey.ORIGINAL_ICONS))
        }
    }

    @Test
    fun aFileWithoutTheOriginalIconsReadsAsOff() {
        val ready = parseText(MINIMAL_BACKUP) as BackupReady

        assertEquals(false, ready.document.settings.flags.getValue(SettingKey.ORIGINAL_ICONS))
    }

    @Test
    fun aFileWithTheIconStyleThatIsGoneReadsAsTheWallpaperColours() {
        val ready = parseText(
            """{"formatName":"dastlauncher-backup","formatVersion":1,"appVersion":"1","writtenOn":"2026-12-12",""" +
                """"settings":{"material_symbols_default":true,"unknown_app_icon_fallback":"ring"}}""",
        ) as BackupReady

        assertEquals(false, ready.document.settings.flags.getValue(SettingKey.ORIGINAL_ICONS))
        assertTrue(ready.invalidSections.isEmpty())
    }

    @Test
    fun originalIconsOfTheWrongTypeReadsAsOff() {
        val ready = parseText(
            """{"formatName":"dastlauncher-backup","formatVersion":1,"appVersion":"1","writtenOn":"2026-12-12",""" +
                """"settings":{"original_icons":"sparkles"}}""",
        ) as BackupReady

        assertEquals(false, ready.document.settings.flags.getValue(SettingKey.ORIGINAL_ICONS))
    }

    @Test
    fun popupOwnerRoundTripsAndAnOlderFileReadsAsHomeless() {
        val json = exportJson(
            BackupSettings(),
            listOf(
                StoredWidget(
                    providerPackage = "com.example.popup",
                    providerClass = ".PopupWidget",
                    profile = StoredProfile.PERSONAL,
                    profileSerial = 0L,
                    appWidgetId = null,
                    layout = WidgetLayout(
                        surface = WidgetSurface.APP_SHEET,
                        hostAppKey = "app:com.example.mail:0",
                        heightDp = 64,
                        savedLabel = "popup",
                    ),
                ),
            ),
        )
        val ready = BackupCodec.parse(json.encodeToByteArray()) as BackupReady
        val written = ready.document.layout.widgets.single()
        assertEquals("app:com.example.mail:0", written.layout.hostAppKey)
        assertEquals(WidgetSurface.APP_SHEET, written.layout.surface)

        val older = parseText(backupWithWidgets(widgetJson("plain"))) as BackupReady
        assertNull(older.document.layout.widgets.single().layout.hostAppKey)
    }

    private fun storedWidget(
        label: String,
        surface: WidgetSurface,
        sortOrder: Int,
        fullWidth: Boolean,
        fillsScreen: Boolean = false,
        replacesClock: Boolean = false,
        hostAppKey: String? = null,
    ) = StoredWidget(
        providerPackage = "com.example.$label",
        providerClass = ".Widget",
        profile = StoredProfile.PERSONAL,
        profileSerial = 0L,
        appWidgetId = null,
        layout = WidgetLayout(
            surface = surface,
            hostAppKey = hostAppKey,
            heightDp = 64,
            savedLabel = label,
            fullWidth = fullWidth,
            sortOrder = sortOrder,
            fillsScreen = fillsScreen,
            replacesClock = replacesClock,
        ),
    )

    private fun exportJson(settings: BackupSettings, widgets: List<StoredWidget> = emptyList()): String {
        val document = BackupCodec.export(
            ExportRequest(
                appVersion = "1",
                writtenOn = LocalDate.of(2026, 12, 12),
                includeUsageHistory = false,
                settings = settings,
                webSearch = standardWebSearch(),
                stored = StoredLauncherData(widgets = widgets),
            ),
        )
        return BackupCodec.serialise(document)
    }

    private fun backupWithWidgets(widgets: String): String =
        """{"formatName":"dastlauncher-backup","formatVersion":1,"appVersion":"1","writtenOn":"2026-12-12",""" +
            """"widgets":[$widgets]}"""

    private fun widgetJson(label: String, extra: String = ""): String =
        """{"providerPackage":"com.example.$label","providerClass":".Widget","profileKind":"personal",""" +
            """"surface":"home_inline","stackOrder":0,"heightDp":64,"savedLabel":"$label"$extra}"""
}
