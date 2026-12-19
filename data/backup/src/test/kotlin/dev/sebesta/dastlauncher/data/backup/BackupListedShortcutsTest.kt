package dev.sebesta.dastlauncher.data.backup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/**
 * The listed-shortcuts section: a PWA's registry record and the placements only it can carry. A file
 * from before the section keeps the registry; a dead shortcut is pruned and reported, not restored.
 */
class BackupListedShortcutsTest {
    private val browser = ref("com.example.browser", ".Main")
    private val pwa = ListedShortcut(
        packageName = "com.example.browser",
        shortcutId = "pwa-1",
        profileKind = ProfileKind.PERSONAL,
        favouriteOrder = 2,
        folder = ListedShortcutFolder(name = "Reading", order = 1, memberOrder = 0),
        customLabel = "News",
    )

    @Test
    fun `a listed shortcut with its placements round trips`() {
        val document = document().copy(layout = BackupLayout(listedShortcuts = listOf(pwa)))
        val read = parseText(BackupCodec.serialise(document)) as BackupReady
        assertEquals(listOf(pwa), read.document.layout.listedShortcuts)
        assertFalse(BackupSection.LISTED_SHORTCUTS in read.invalidSections)
        assertFalse(BackupSection.LISTED_SHORTCUTS in read.missingSections)
    }

    @Test
    fun `an empty section round trips as empty, not as missing`() {
        val document = document().copy(layout = BackupLayout(listedShortcuts = emptyList()))
        val text = BackupCodec.serialise(document)
        assertTrue(text.contains("\"listedShortcuts\""))
        val read = parseText(text) as BackupReady
        assertEquals(emptyList<ListedShortcut>(), read.document.layout.listedShortcuts)
    }

    @Test
    fun `a file without the section keeps the registry and does not warn`() {
        val read = parseText(MINIMAL_BACKUP) as BackupReady
        assertNull(read.document.layout.listedShortcuts)
        assertFalse(BackupSection.LISTED_SHORTCUTS in read.missingSections)
        val plan = requirePlan(plan(read.document, installed(browser)))
        assertNull(plan.applied.listedShortcuts)
        assertTrue(plan.warnings.none { it == BackupCodec.MISSING_SECTIONS_WARNING })
    }

    @Test
    fun `re-encoding a document without the section does not invent one`() {
        val text = BackupCodec.serialise(document())
        assertFalse(text.contains("listedShortcuts"))
    }

    @Test
    fun `an unreadable section is invalid and keeps the registry`() {
        val read = parseText(
            """{"formatName":"dastlauncher-backup","formatVersion":1,"appVersion":"1",""" +
                """"writtenOn":"2026-12-12","listedShortcuts":[{"packageName":"com.example.browser"}]}""",
        ) as BackupReady
        assertNull(read.document.layout.listedShortcuts)
        assertTrue(BackupSection.LISTED_SHORTCUTS in read.invalidSections)
        val plan = requirePlan(
            plan(
                read.document,
                installed(browser),
                invalid = setOf(BackupSection.LISTED_SHORTCUTS),
            ),
        )
        assertNull(plan.applied.listedShortcuts)
    }

    @Test
    fun `a private record is dropped, never kept as personal`() {
        val read = parseText(
            """{"formatName":"dastlauncher-backup","formatVersion":1,"appVersion":"1",""" +
                """"writtenOn":"2026-12-12","listedShortcuts":[""" +
                """{"packageName":"com.example.browser","shortcutId":"pwa-1","profileKind":"private"}]}""",
        ) as BackupReady
        assertEquals(emptyList<ListedShortcut>(), read.document.layout.listedShortcuts)
    }

    @Test
    fun `export writes the registry and drops private and blank records`() {
        val exported = BackupCodec.export(
            ExportRequest(
                appVersion = "1.0.0",
                writtenOn = LocalDate.of(2026, 12, 12),
                includeUsageHistory = false,
                settings = BackupSettings(),
                webSearch = document().webSearch,
                stored = StoredLauncherData(
                    listedShortcuts = listOf(
                        StoredListedShortcut(
                            packageName = "com.example.browser",
                            shortcutId = "pwa-1",
                            profile = StoredProfile.PERSONAL,
                            favouriteOrder = 2,
                            folder = StoredListedShortcutFolder("Reading", 1, 0),
                            customLabel = "News",
                        ),
                        StoredListedShortcut(
                            packageName = "com.example.secret",
                            shortcutId = "pwa-2",
                            profile = StoredProfile.PRIVATE,
                        ),
                        StoredListedShortcut(
                            packageName = " ",
                            shortcutId = "pwa-3",
                            profile = StoredProfile.PERSONAL,
                        ),
                    ),
                ),
            ),
        )
        assertEquals(listOf(pwa), exported.layout.listedShortcuts)
        assertFalse(BackupCodec.serialise(exported).contains("secret"))
    }

    @Test
    fun `a live listed shortcut is planned with its placements`() {
        val plan = requirePlan(plan(listedDocument(pwa), installed(browser)))
        assertEquals(listOf(pwa), plan.applied.listedShortcuts)
        assertTrue(plan.skipped.isEmpty())
    }

    @Test
    fun `an uninstalled owner prunes the record as a missing app`() {
        val plan = requirePlan(plan(listedDocument(pwa), installed(ref("com.example.other"))))
        assertEquals(emptyList<ListedShortcut>(), plan.applied.listedShortcuts)
        assertEquals(
            listOf(SkippedItem(BackupSection.LISTED_SHORTCUTS, SkipReason.MISSING_APP, pwa.packageName)),
            plan.skipped,
        )
        assertEquals(1, plan.counts.missingApps)
    }

    @Test
    fun `a shortcut the owner no longer publishes is pruned as a missing shortcut`() {
        val plan = requirePlan(
            plan(listedDocument(pwa), installed(browser), liveShortcuts = emptySet()),
        )
        assertEquals(emptyList<ListedShortcut>(), plan.applied.listedShortcuts)
        assertEquals(
            listOf(
                SkippedItem(BackupSection.LISTED_SHORTCUTS, SkipReason.MISSING_SHORTCUT, pwa.packageName),
            ),
            plan.skipped,
        )
        assertEquals(1, plan.counts.missingShortcuts)
    }

    @Test
    fun `a shortcut that could not be asked about is kept`() {
        // liveShortcuts null: no home role or a locked profile. Not knowing must not prune.
        val plan = requirePlan(plan(listedDocument(pwa), installed(browser), liveShortcuts = null))
        assertEquals(listOf(pwa), plan.applied.listedShortcuts)
    }

    @Test
    fun `a work listed shortcut without a work profile is pruned`() {
        val work = pwa.copy(profileKind = ProfileKind.WORK)
        val plan = requirePlan(plan(listedDocument(work), installed(browser), workProfile = false))
        assertEquals(emptyList<ListedShortcut>(), plan.applied.listedShortcuts)
        assertEquals(SkipReason.MISSING_WORK_PROFILE, plan.skipped.single().reason)
        assertEquals(1, plan.counts.missingWorkProfiles)
    }

    @Test
    fun `an unselected section replaces nothing`() {
        val plan = requirePlan(
            plan(
                listedDocument(pwa),
                installed(browser),
                selected = BackupSection.entries.toSet() - BackupSection.LISTED_SHORTCUTS,
            ),
        )
        assertNull(plan.applied.listedShortcuts)
    }

    private fun listedDocument(vararg listed: ListedShortcut): BackupDocument =
        document().copy(layout = BackupLayout(listedShortcuts = listed.toList()))

    private fun plan(
        document: BackupDocument,
        apps: List<InstalledApp>,
        workProfile: Boolean = false,
        selected: Set<BackupSection> = BackupSection.entries.toSet(),
        invalid: Set<BackupSection> = emptySet(),
        liveShortcuts: Set<ShortcutReference>? = null,
    ): ImportOutcome = BackupCodec.planImport(
        ImportRequest(
            ready = BackupReady(document, invalid),
            device = DeviceSnapshot(
                appIndexLoaded = true,
                installedApps = apps,
                installedIconPacks = emptySet(),
                workProfilePresent = workProfile,
                liveShortcuts = liveShortcuts,
            ),
            currentSettings = document.settings,
            currentWebSearch = document.webSearch,
            currentLayout = BackupLayout(),
            currentUsage = emptyList(),
            selectedSections = selected,
        ),
    )
}
