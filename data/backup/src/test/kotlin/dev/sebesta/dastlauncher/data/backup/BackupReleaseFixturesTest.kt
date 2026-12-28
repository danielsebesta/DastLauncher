package dev.sebesta.dastlauncher.data.backup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupReleaseFixturesTest {
    @Test
    fun aBackupFrom015RestoresFully() {
        assertRestoresFully("0.1.5", DEFAULT_LETTER_SP, DEFAULT_SPACING)
    }

    @Test
    fun aBackupFrom016RestoresFully() {
        assertRestoresFully("0.1.6", DEFAULT_LETTER_SP, DEFAULT_SPACING)
    }

    @Test
    fun aBackupFrom017CarriesTheCompactRailOverToTheSlider() {
        assertRestoresFully("0.1.7", COMPACT_LETTER_SP, FULL_SPACING)
    }

    @Test
    fun valuesOlderVersionsNeverWroteAreLeftAsTheyAre() {
        for (version in VERSIONS) {
            val settings = checkNotNull(planOf(version).applied.settings)
            val written = settings.flags.keys + settings.numbers.keys + settings.lists.keys

            assertFalse(version, SettingKey.RAIL_SHOWN in written)
            assertFalse(version, SettingKey.SEARCH_SOURCE_CONTACTS in written)
            assertFalse(version, SettingKey.CLOCK_DOTS_SIZE_PERCENT in written)
            assertFalse(version, SettingKey.USAGE_BREAKER_APPS in written)
        }
    }

    private fun assertRestoresFully(version: String, expectedLetterSp: Int, expectedSpacing: Int) {
        val ready = BackupCodec.parse(fixture(version)) as BackupReady
        val plan = planOf(version)
        val settings = checkNotNull(plan.applied.settings)

        assertEquals(version, ready.document.appVersion)
        assertEquals(emptySet<BackupSection>(), ready.invalidSections)
        assertEquals(emptySet<BackupSection>(), ready.missingSections)
        assertEquals(setOf(BackupSection.ICON_CHOICES), ready.keptSections)
        assertEquals(null, plan.applied.iconChoices)
        assertEquals(emptyList<SkippedItem>(), plan.skipped)
        assertEquals(SettingKey.THEME_DARK, settings.choices[SettingKey.THEME])
        assertEquals(true, settings.flags[SettingKey.BLACK_BACKGROUND])
        assertEquals(SettingKey.THUMB_LEFT, settings.choices[SettingKey.THUMB_SIDE])
        assertEquals(30, settings.numbers[SettingKey.HOME_DIM_PERCENT])
        assertEquals(false, settings.flags[SettingKey.SHOW_LABELS])
        assertEquals(false, settings.flags[SettingKey.RAIL_HAPTIC_TICK])
        assertEquals(expectedLetterSp, settings.numbers[SettingKey.RAIL_LETTER_SP])
        assertEquals(expectedSpacing, settings.numbers[SettingKey.RAIL_SPACING_PERCENT])
        assertEquals(SettingKey.DAST_ACTION_FLASHLIGHT, settings.choices[SettingKey.DAST_BUTTON_TAP])
        assertEquals(SettingKey.LOCK_SCREEN, settings.choices[SettingKey.GESTURE_DOUBLE_TAP])
        assertEquals(listOf("07:30", "18:00"), settings.lists[SettingKey.NOTIFICATION_SUMMARY_TIMES])
        assertEquals(12, settings.numbers[SettingKey.USAGE_BREAKER_PAUSE_SECONDS])
        assertEquals(WebSearchId.STARTPAGE, plan.applied.webSearch?.defaultEngineId)
        assertLayout(plan)
    }

    private fun assertLayout(plan: ImportPlan) {
        assertEquals(listOf(0, 2), plan.applied.favourites?.map { it.order })
        assertEquals(2, plan.applied.folders?.single()?.items?.size)
        assertEquals("Post", plan.applied.renames?.single()?.label)
        assertEquals(2, plan.applied.hiddenApps?.size)
        assertEquals(setOf(PopupContentBlock.WIDGET), plan.applied.popupContent?.single()?.hidden)
        val widgets = checkNotNull(plan.extras.widgets)
        assertEquals(3, widgets.size)
        assertEquals(2, widgets.count { it.layout.stackId == "stack-1" })
        assertTrue(widgets.single { it.layout.savedLabel == "Clock" }.layout.replacesClock)
        assertEquals("Write", plan.applied.listedShortcuts?.single()?.customLabel)
        val mode = checkNotNull(plan.applied.modes?.single())
        assertEquals(listOf(1, 2, 3, 4, 5), mode.scheduleDays)
        assertEquals(WORK_START, mode.scheduleStartMinute)
        assertEquals(1, mode.hidden.size)
    }

    @Test
    fun anEmptyIconSectionOfTheCurrentFormatClearsTheChoices() {
        val text = fixture("0.1.7").decodeToString().replace("\"iconChoices\": []", "\"appIcons\": []")
        val ready = BackupCodec.parse(text.encodeToByteArray()) as BackupReady

        assertEquals(emptySet<BackupSection>(), ready.keptSections)
        assertEquals(emptyList<IconChoice>(), planOf(text.encodeToByteArray()).applied.iconChoices)
    }

    private fun planOf(version: String): ImportPlan = planOf(fixture(version))

    private fun planOf(bytes: ByteArray): ImportPlan {
        val ready = BackupCodec.parse(bytes) as BackupReady
        val outcome = BackupCodec.planImport(
            ImportRequest(
                ready = ready,
                device = DeviceSnapshot(
                    appIndexLoaded = true,
                    installedApps = INSTALLED,
                    installedIconPacks = setOf("com.example.icons"),
                    workProfilePresent = true,
                ),
                currentSettings = BackupSettings(),
                currentWebSearch = ready.document.webSearch,
                currentLayout = BackupLayout(),
                currentUsage = emptyList(),
                selectedSections = BackupSection.entries.toSet(),
            ),
        )
        return requirePlan(outcome)
    }

    private fun fixture(version: String): ByteArray {
        val name = "releases/dastlauncher-backup-$version.json"
        return checkNotNull(javaClass.classLoader.getResourceAsStream(name)).use { it.readBytes() }
    }

    private companion object {
        val VERSIONS = listOf("0.1.5", "0.1.6", "0.1.7")
        const val DEFAULT_LETTER_SP = 14
        const val COMPACT_LETTER_SP = 15
        const val FULL_SPACING = 100
        const val DEFAULT_SPACING = 15
        const val WORK_START = 540
        val INSTALLED = installed(
            ref("com.example.mail", ".Inbox"),
            ref("com.example.camera"),
            ref("com.example.notes"),
            ref("com.example.work", profileKind = ProfileKind.WORK),
            ref("com.example.games"),
            ref("com.example.shop"),
            ref("com.example.music"),
            ref("com.example.weather", ".Forecast"),
        )
    }
}
