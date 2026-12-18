package dev.sebesta.dastlauncher.data.apps

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.ProfileKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Test
import java.text.Collator
import java.util.Locale

/** Ordering inside one letter section, alphabetical and by usage. */
class WithinSectionSortingTest {
    private val czech: Collator = Collator.getInstance(Locale.forLanguageTag("cs"))

    private fun entry(
        label: String,
        kind: ProfileKind = ProfileKind.Personal,
        serial: Long = 0,
        packageName: String = "example.$label",
        activityName: String = "example.Main",
    ) = AppEntry(
        id = AppEntryId(packageName, activityName, serial),
        label = label,
        profileKind = kind,
        section = "A",
    )

    private fun labels(entries: List<AppEntry>): List<String> = entries.map { it.label }

    @Test
    fun `alphabetical order follows the given collator not code points`() {
        val entries = listOf(entry("Četa"), entry("Cesta"), entry("Chata"), entry("Hora"))

        val sorted = sortWithinSection(entries, WithinSectionSortMode.Alphabetical, labelComparator = czech)

        // Czech: c, then č as its own letter, then h, then the ch digraph.
        assertEquals(listOf("Cesta", "Četa", "Hora", "Chata"), labels(sorted))
    }

    @Test
    fun `alphabetical ties break personal before work then serial package and activity`() {
        val work = entry("Alpha", ProfileKind.Work, serial = 10, packageName = "example.a")
        val clone = entry("Alpha", ProfileKind.Clone, serial = 11, packageName = "example.a")
        val personalLaterSerial = entry("Alpha", serial = 2, packageName = "example.a")
        val personal = entry("Alpha", serial = 0, packageName = "example.z")
        val personalSameSerial = entry("Alpha", serial = 0, packageName = "example.a", activityName = "example.Z")
        val personalSamePackage = entry("Alpha", serial = 0, packageName = "example.a", activityName = "example.A")

        val sorted = sortWithinSection(
            listOf(work, clone, personalLaterSerial, personal, personalSameSerial, personalSamePackage),
            WithinSectionSortMode.Alphabetical,
            labelComparator = czech,
        )

        assertEquals(
            listOf(personalSamePackage, personalSameSerial, personal, personalLaterSerial, work, clone),
            sorted,
        )
    }

    @Test
    fun `usage order is score descending with alphabetical order inside equal scores`() {
        val bravo = entry("Bravo")
        val alpha = entry("Alpha")
        val charlie = entry("Charlie")
        val scores = mapOf("Bravo" to 2.0, "Alpha" to 2.0, "Charlie" to 9.0)

        val sorted = sortWithinSection(
            listOf(bravo, alpha, charlie),
            WithinSectionSortMode.Usage,
            scoreOf = { scores.getValue(it.label) },
            labelComparator = czech,
        )

        assertEquals(listOf("Charlie", "Alpha", "Bravo"), labels(sorted))
    }

    @Test
    fun `usage order with no scores is the alphabetical order`() {
        val entries = listOf(entry("Charlie"), entry("Alpha"), entry("Bravo"))

        val sorted = sortWithinSection(entries, WithinSectionSortMode.Usage, labelComparator = czech)

        assertEquals(listOf("Alpha", "Bravo", "Charlie"), labels(sorted))
    }

    @Test
    fun `a negative score sorts below an unscored entry`() {
        val scored = entry("Alpha")
        val unscored = entry("Bravo")

        val sorted = sortWithinSection(
            listOf(scored, unscored),
            WithinSectionSortMode.Usage,
            scoreOf = { if (it.label == "Alpha") -1.0 else 0.0 },
            labelComparator = czech,
        )

        assertEquals(listOf("Bravo", "Alpha"), labels(sorted))
    }

    @Test
    fun `the input list is never mutated and empty stays empty`() {
        val entries = mutableListOf(entry("Bravo"), entry("Alpha"))

        val sorted = sortWithinSection(entries, WithinSectionSortMode.Alphabetical, labelComparator = czech)

        assertNotSame(entries, sorted)
        assertEquals(listOf("Bravo", "Alpha"), labels(entries))
        assertEquals(
            emptyList<AppEntry>(),
            sortWithinSection(emptyList(), WithinSectionSortMode.Usage, labelComparator = czech),
        )
    }
}
