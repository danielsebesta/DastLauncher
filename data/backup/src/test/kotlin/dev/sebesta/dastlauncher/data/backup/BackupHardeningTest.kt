package dev.sebesta.dastlauncher.data.backup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Regression tests for the backup security/reliability audit fixes. */
class BackupHardeningTest {
    @Test
    fun missingSectionsAreNamedAndWarnedAbout() {
        val ready = parseText(MINIMAL_BACKUP) as BackupReady

        assertTrue(BackupSection.RENAMES in ready.missingSections)
        assertTrue(BackupSection.SETTINGS in ready.missingSections)
        assertFalse(BackupSection.USAGE_HISTORY in ready.missingSections)

        val summary = requirePlan(
            BackupCodec.planImport(
                ImportRequest(
                    ready = ready,
                    device = DeviceSnapshot(
                        appIndexLoaded = true,
                        installedApps = installed(ref("com.example.mail")),
                        installedIconPacks = emptySet(),
                        workProfilePresent = false,
                    ),
                    currentSettings = BackupSettings(),
                    currentWebSearch = ready.document.webSearch,
                    currentLayout = BackupLayout(),
                    currentUsage = emptyList(),
                    selectedSections = BackupSection.entries.toSet(),
                ),
            ),
        )
        assertTrue(BackupCodec.MISSING_SECTIONS_WARNING in summary.warnings)
    }

    @Test
    fun wronglyTypedKnownSettingInvalidatesTheSection() {
        val json = MINIMAL_BACKUP.dropLast(1) + ""","settings":{"show_labels":"no"}}"""
        val ready = parseText(json) as BackupReady

        assertTrue(BackupSection.SETTINGS in ready.invalidSections)
    }

    @Test
    fun duplicatedRecordsArePlannedOnce() {
        val mail = Favourite(ref("com.example.mail"), 0)
        val summary = requirePlan(
            plan(
                document = document(favourites = listOf(mail, mail.copy(order = 1))),
                apps = installed(ref("com.example.mail")),
            ),
        )

        assertEquals(1, summary.applied.favourites?.size)
    }

    @Test
    fun gestureBoundToAMissingAppIsUnbound() {
        val settings = BackupSettings(
            choices = mapOf(SettingKey.GESTURE_SWIPE_UP to SettingKey.OPEN_APP),
            texts = mapOf(
                "gesture_swipe_up_app_package" to "com.example.gone",
                "gesture_swipe_up_app_activity" to ".Main",
                "gesture_swipe_up_app_profile" to "personal",
            ),
        )
        val summary = requirePlan(
            plan(document = document(settings = settings), apps = installed(ref("com.example.mail"))),
        )

        assertEquals(
            SettingKey.NOTHING,
            summary.applied.settings?.choices?.getValue(SettingKey.GESTURE_SWIPE_UP),
        )
        assertEquals(1, summary.counts.missingApps)
    }

    @Test
    fun lockOutRepairReopensSearchThroughAGesture() {
        val nothing = SettingKey.NOTHING
        val settings = BackupSettings(
            flags = mapOf(SettingKey.GLANCE_SEARCH_BUTTON to false),
            choices = mapOf(
                SettingKey.GESTURE_SWIPE_UP to nothing,
                SettingKey.GESTURE_SWIPE_DOWN to nothing,
                SettingKey.GESTURE_DOUBLE_TAP to nothing,
                SettingKey.GESTURE_LONG_PRESS to nothing,
                SettingKey.GESTURE_ROW_SWIPE_TOWARD_THUMB to nothing,
                SettingKey.GESTURE_ROW_SWIPE_TOWARD_OTHER to nothing,
                SettingKey.GESTURE_HOME_WHILE_HOME to nothing,
            ),
        )
        val summary = requirePlan(
            plan(document = document(settings = settings), apps = installed(ref("com.example.mail"))),
        )

        assertEquals(
            SettingKey.OPEN_SEARCH,
            summary.applied.settings?.choices?.getValue(SettingKey.GESTURE_SWIPE_UP),
        )
        assertTrue(BackupCodec.REPAIR_SEARCH_BUTTON in summary.extras.repairs)
    }

    @Test
    fun unknownWidgetSurfaceDropsTheWidgetAndHeightIsClamped() {
        val widget = { surface: String, height: Int ->
            """{"providerPackage":"com.example.mail","providerClass":".Widget",""" +
                """"profileKind":"personal","surface":"$surface","stackOrder":0,""" +
                """"heightDp":$height,"savedLabel":"Mail","sortOrder":0}"""
        }
        val json = MINIMAL_BACKUP.dropLast(1) +
            ""","widgets":[${widget("future_surface", 100)},${widget("home_inline", 99999)}]}"""
        val ready = parseText(json) as BackupReady

        assertFalse(BackupSection.WIDGETS in ready.invalidSections)
        assertEquals(1, ready.document.layout.widgets.size)
        assertEquals(2_000, ready.document.layout.widgets.single().layout.heightDp)
    }
}
