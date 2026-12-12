package dev.sebesta.dastlauncher.data.search.apps

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.AppIndexStatus
import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.core.model.PrivateSpace
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.search.Availability
import dev.sebesta.dastlauncher.data.search.match.FieldRole
import dev.sebesta.dastlauncher.data.usage.UsageKey
import dev.sebesta.dastlauncher.data.usage.UsageKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import dev.sebesta.dastlauncher.core.model.HiddenLevel as ModelHiddenLevel
import dev.sebesta.dastlauncher.data.search.HiddenLevel as SearchHiddenLevel
import dev.sebesta.dastlauncher.data.usage.ProfileKind as UsageProfileKind

class AppSearchEntriesTest {
    private fun app(
        label: String,
        profile: ProfileKind = ProfileKind.Personal,
        serial: Long = 0,
        suspended: Boolean = false,
        paused: Boolean = false,
    ) = AppEntry(
        id = AppEntryId("com.example.${label.lowercase()}", "Main", serial),
        label = label,
        profileKind = profile,
        section = label.take(1),
        isSuspended = suspended,
        isProfilePaused = paused,
    )

    private fun index(vararg apps: AppEntry, privateSpace: PrivateSpace? = null) = AppIndex(
        status = AppIndexStatus.Ready,
        sections = listOf(AppSection("A", apps.toList())),
        profiles = emptyList(),
        canPauseProfiles = true,
        privateSpace = privateSpace,
    )

    @Test
    fun `an app becomes an entry with its package as a package field`() {
        val entry = index(app("Maps")).toSearchEntries().single()
        assertEquals("Maps", entry.title)
        assertEquals("0/com.example.maps/Main", entry.id)
        assertEquals(FieldRole.Package, entry.fields.single().role)
        assertEquals("com.example.maps", entry.fields.single().text)
        assertEquals(UsageKey(UsageKind.App, "com.example.maps/Main", UsageProfileKind.Personal), entry.usageKey)
    }

    @Test
    fun `a renamed app keeps its system label as another way to find it`() {
        val entry = index(app("Maps").copy(label = "Zmapy")).toSearchEntries().single()
        assertEquals("Zmapy", entry.title)
        assertEquals(
            listOf(FieldRole.Package to "com.example.maps", FieldRole.Other to "Maps"),
            entry.fields.map { it.role to it.text },
        )
    }

    @Test
    fun `an app with no custom label has only the package beside its title`() {
        val entry = index(app("Maps")).toSearchEntries().single()
        assertEquals(listOf(FieldRole.Package), entry.fields.map { it.role })
    }

    @Test
    fun `hidden levels reach search, where never is dropped before matching`() {
        val entries = index(
            app("Searchable").copy(hiddenLevel = ModelHiddenLevel.SearchOnly),
            app("Gone").copy(hiddenLevel = ModelHiddenLevel.Never),
        ).toSearchEntries()
        assertEquals(
            listOf(SearchHiddenLevel.SearchOnly, SearchHiddenLevel.Never),
            entries.map { it.hidden },
        )
    }

    @Test
    fun `the same component in two profiles gets two entries and two usage keys`() {
        val entries = index(app("Mail", serial = 0), app("Mail", ProfileKind.Work, serial = 10)).toSearchEntries()
        assertEquals(2, entries.map { it.id }.toSet().size)
        assertEquals(setOf(UsageProfileKind.Personal, UsageProfileKind.Work), entries.map { it.profile }.toSet())
    }

    @Test
    fun `a clone profile is counted as work`() {
        val entry = index(app("Chat", ProfileKind.Clone, serial = 11)).toSearchEntries().single()
        assertEquals(UsageProfileKind.Work, entry.profile)
    }

    @Test
    fun `suspended and paused apps rank behind available ones`() {
        val entries = index(app("A", suspended = true), app("B", ProfileKind.Work, paused = true)).toSearchEntries()
        assertEquals(listOf(Availability.Suspended, Availability.Paused), entries.map { it.availability })
    }

    @Test
    fun `an unlocked private space is searchable and records no usage`() {
        val secret = app("Vault", ProfileKind.Private, serial = 20)
        val entries = index(app("Maps"), privateSpace = PrivateSpace(20, false, null, listOf(secret))).toSearchEntries()
        assertEquals(listOf("Maps", "Vault"), entries.map { it.title })
        assertNull(entries.last().usageKey)
        assertNull(secret.usageKey())
    }

    @Test
    fun `a locked private space gives nothing`() {
        val secret = app("Vault", ProfileKind.Private, serial = 20)
        val locked = PrivateSpace(20, true, null, listOf(secret))
        assertEquals(listOf("Maps"), index(app("Maps"), privateSpace = locked).toSearchEntries().map { it.title })
    }
}
