package dev.sebesta.dastlauncher.data.apps

import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.core.model.ProfileKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/** The cold-start catalog snapshot: what it restores, what it refuses, and what icon warming may read from it. */
class CatalogSnapshotStoreTest {
    @get:Rule
    val folder = TemporaryFolder()

    private fun entry(
        label: String,
        section: String = label.take(1).uppercase(),
        sectionOrder: Int = 0,
        normalizedSortKey: String = label.lowercase(),
        serial: Long = 0,
        kind: SnapshotProfileKind = SnapshotProfileKind.Personal,
        hiddenLevel: String = HiddenLevel.Shown.name,
    ) = SnapshotEntry(
        packageName = "example.${label.lowercase()}",
        activityName = "example.Main",
        profileSerial = serial,
        profileKind = kind,
        label = label,
        systemLabel = label,
        normalizedSortKey = normalizedSortKey,
        sectionOrder = sectionOrder,
        sectionLetter = section,
        hiddenLevel = hiddenLevel,
    )

    private fun snapshot(entries: List<SnapshotEntry>) = AppCatalogSnapshot(
        localeTags = listOf("cs"),
        ownPackageName = "example.launcher",
        profiles = listOf(
            SnapshotProfile(serial = 0, kind = SnapshotProfileKind.Personal),
            SnapshotProfile(serial = 10, kind = SnapshotProfileKind.Work, isPaused = true),
        ),
        entries = entries,
    )

    @Test
    fun `restoring sorts by section order then normalized key and groups sections`() {
        val restored = snapshot(
            listOf(
                entry("Charlie", sectionOrder = 2),
                entry("Bravo", sectionOrder = 1),
                entry("Alpha", sectionOrder = 0),
                entry("Alfa", sectionOrder = 0, normalizedSortKey = "alfa"),
            ),
        ).toAppIndex(isHomeApp = true, supportsPrivateSpace = true)

        assertEquals(listOf("A", "B", "C"), restored.sections.map { it.label })
        assertEquals(listOf("Alfa", "Alpha", "Bravo", "Charlie"), restored.entries.map { it.label })
        assertTrue(restored.canPauseProfiles)
        assertTrue(restored.isPrivateSpaceEntryAvailable)
        // A snapshot never carries a private space, however it is restored.
        assertNull(restored.privateSpace)
    }

    @Test
    fun `restoring without the home role offers neither pausing nor the private entry`() {
        val restored = snapshot(listOf(entry("Alpha"))).toAppIndex(isHomeApp = false, supportsPrivateSpace = true)

        assertFalse(restored.canPauseProfiles)
        assertFalse(restored.isPrivateSpaceEntryAvailable)
        assertFalse(
            snapshot(listOf(entry("Alpha"))).toAppIndex(isHomeApp = true, supportsPrivateSpace = false)
                .isPrivateSpaceEntryAvailable,
        )
    }

    @Test
    fun `entries of a paused profile restore as paused and no entry restores as new`() {
        val restored = snapshot(
            listOf(
                entry("Alpha"),
                entry("Beta", serial = 10, kind = SnapshotProfileKind.Work),
            ),
        ).toAppIndex(isHomeApp = true, supportsPrivateSpace = false)

        assertEquals(false, restored.entries.first { it.label == "Alpha" }.isProfilePaused)
        assertEquals(true, restored.entries.first { it.label == "Beta" }.isProfilePaused)
        assertTrue(restored.entries.none { it.isNew })
        assertEquals(listOf(ProfileKind.Personal, ProfileKind.Work), restored.profiles.map { it.kind })
        assertEquals(listOf(false, true), restored.profiles.map { it.isPaused })
    }

    @Test
    fun `an unknown stored hidden level restores as shown and known ones keep theirs`() {
        assertEquals(HiddenLevel.Shown, entry("Alpha", hiddenLevel = "Gone").toAppEntry().hiddenLevel)
        assertEquals(HiddenLevel.Never, entry("Alpha", hiddenLevel = "Never").toAppEntry().hiddenLevel)
        assertEquals(HiddenLevel.SearchOnly, entry("Alpha", hiddenLevel = "SearchOnly").toAppEntry().hiddenLevel)
    }

    @Test
    fun `snapshot values print counts and kinds only`() {
        val snapshot = snapshot(listOf(entry("Secretname")))

        assertEquals(
            "AppCatalogSnapshot(formatVersion=1, profileCount=2, entryCount=1)",
            snapshot.toString(),
        )
        assertFalse(snapshot.entries.single().toString().contains("Secretname"))
        assertFalse(snapshot.entries.single().toString().contains("example.secretname"))
    }

    private fun store(file: File = File(folder.root, "snapshot.json")) = FileAppCatalogSnapshotStore(file)

    @Test
    fun `a written snapshot reads back and leaves no temp file`() {
        val file = File(folder.root, "nested/snapshot.json")
        val store = store(file)
        val snapshot = snapshot(listOf(entry("Alpha"), entry("Beta", serial = 10, kind = SnapshotProfileKind.Work)))

        store.write(snapshot)

        assertEquals(snapshot, store.read())
        assertFalse(File(file.parentFile, "snapshot.json.tmp").exists())
    }

    @Test
    fun `writing an empty snapshot invalidates instead of persisting nothing`() {
        val file = File(folder.root, "snapshot.json")
        val store = store(file)
        store.write(snapshot(listOf(entry("Alpha"))))
        assertTrue(file.isFile)

        store.write(AppCatalogSnapshot())

        assertFalse(file.exists())
        assertNull(store.read())
    }

    @Test
    fun `a corrupt file reads as nothing and is deleted`() {
        val file = File(folder.root, "snapshot.json")
        file.writeText("{not json")

        assertNull(store(file).read())
        assertFalse(file.exists())
    }

    @Test
    fun `a snapshot of another format version reads as nothing and is deleted`() {
        val file = File(folder.root, "snapshot.json")
        val store = store(file)
        store.write(snapshot(listOf(entry("Alpha"))).copy(formatVersion = 99))

        assertNull(store.read())
        assertFalse(file.exists())
    }

    @Test
    fun `a missing file reads as nothing and invalidate is harmless`() {
        val store = store()

        assertNull(store.read())
        store.invalidate()
        assertNull(store.read())
        assertNull(AppCatalogSnapshotStore.NoOp.read())
    }

    @Test
    fun `unknown keys in the stored json are ignored`() {
        val file = File(folder.root, "snapshot.json")
        val store = store(file)
        store.write(snapshot(listOf(entry("Alpha"))))
        file.writeText(file.readText().replaceFirst("{", "{\"futureField\":true,"))

        assertEquals(listOf("Alpha"), store.read()?.entries?.map { it.label })
    }

    @Test
    fun `icon warming reads shown entries of unpaused profiles up to the limit`() {
        val catalog = SnapshotAppIconCatalog(
            object : AppCatalogSnapshotStore {
                override fun read(): AppCatalogSnapshot = snapshot(
                    listOf(
                        entry("Alpha"),
                        entry("Hidden", hiddenLevel = HiddenLevel.Never.name),
                        entry("Beta", serial = 10, kind = SnapshotProfileKind.Work),
                        entry("Gamma"),
                    ),
                )

                override fun write(snapshot: AppCatalogSnapshot) = Unit

                override fun invalidate() = Unit
            },
        )

        assertEquals(listOf("example.alpha", "example.gamma"), catalog.readWarmupIds(10).map { it.packageName })
        assertEquals(listOf("example.alpha"), catalog.readWarmupIds(1).map { it.packageName })
        assertEquals(emptyList<Any>(), catalog.readWarmupIds(0))
        assertEquals(emptyList<Any>(), catalog.readWarmupIds(-1))
    }

    @Test
    fun `icon warming with no snapshot reads nothing`() {
        assertEquals(emptyList<Any>(), SnapshotAppIconCatalog(AppCatalogSnapshotStore.NoOp).readWarmupIds(5))
    }
}
