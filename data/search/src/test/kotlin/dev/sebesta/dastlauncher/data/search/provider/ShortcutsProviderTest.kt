package dev.sebesta.dastlauncher.data.search.provider

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.AppIndexStatus
import dev.sebesta.dastlauncher.core.model.AppProfile
import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.core.model.PrivateSpace
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.library.CustomLabel
import dev.sebesta.dastlauncher.data.library.LibraryTarget
import dev.sebesta.dastlauncher.data.library.ShortcutKey
import dev.sebesta.dastlauncher.data.search.EntryResult
import dev.sebesta.dastlauncher.data.search.SearchEntry
import dev.sebesta.dastlauncher.data.search.SearchField
import dev.sebesta.dastlauncher.data.search.SearchQuery
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.match.FieldRole
import dev.sebesta.dastlauncher.data.search.settings.SettingPageShortcuts
import dev.sebesta.dastlauncher.data.search.shortcuts.ShortcutId
import dev.sebesta.dastlauncher.data.search.shortcuts.ShortcutRecord
import dev.sebesta.dastlauncher.data.search.shortcuts.ShortcutSource
import dev.sebesta.dastlauncher.data.search.support.withTransliteration
import dev.sebesta.dastlauncher.data.usage.InMemoryUsageStore
import dev.sebesta.dastlauncher.data.usage.UsageKind
import dev.sebesta.dastlauncher.data.library.ProfileKind as StoredProfileKind
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** App shortcuts in search: the home role they need, both labels, and the app each row belongs to. */
@OptIn(ExperimentalCoroutinesApi::class)
class ShortcutsProviderTest {
    private val calendar = app("Calendar", "com.example.calendar")
    private val settingsApp = app("Settings", SETTINGS_PACKAGE)
    private val mail = app("Mail", "com.example.mail")
    private val vault = app("Vault", "com.example.vault", ProfileKind.Private)
    private val index = MutableStateFlow(
        indexOf(
            listOf(calendar, mail),
            privateSpace = PrivateSpace(
                serial = 11,
                isLocked = false,
                isHiddenWhenLocked = null,
                entries = listOf(vault),
            ),
        ),
    )
    private val shortcuts = FakeShortcutSource(host = true)

    init {
        shortcuts.put(
            calendar,
            ShortcutRecord("new-event", "New event", "New calendar event"),
            ShortcutRecord("search", "Search", "Search your calendar"),
            ShortcutRecord("nameless", null, null),
        )
        shortcuts.put(mail, ShortcutRecord("compose", "Compose", null))
        shortcuts.put(vault, ShortcutRecord("note", "Secret note", null))
    }

    private fun TestScope.provider(settingPages: SettingPageShortcuts = SettingPageShortcuts.None) = ShortcutsProvider(
        index,
        shortcuts,
        EntryProviderFactory(InMemoryUsageStore(), withTransliteration, Dispatchers.Unconfined),
        backgroundScope,
        settingPages = { settingPages },
    )

    private fun TestScope.listedProvider(
        listed: List<ShortcutKey>,
        labels: List<CustomLabel> = emptyList(),
    ) = ShortcutsProvider(
        index = index,
        shortcuts = shortcuts,
        factory = EntryProviderFactory(InMemoryUsageStore(), withTransliteration, Dispatchers.Unconfined),
        scope = backgroundScope,
        listedShortcuts = flowOf(listed),
        customLabels = flowOf(labels),
    )

    private fun withProfiles(vararg profiles: AppProfile) {
        index.value = index.value.copy(profiles = profiles.toList())
    }

    /** The device-settings rows this device offers: Wi-Fi, Bluetooth and Display, with their Czech names. */
    private fun offeredPages() = SettingPageShortcuts(
        settingsPackage = SETTINGS_PACKAGE,
        pages = listOf(
            page("wifi", "Wi-Fi", "Wi-Fi"),
            page("bluetooth", "Bluetooth", "Bluetooth"),
            page("display", "Display", "Displej"),
        ),
        normalizer = withTransliteration,
    )

    private fun page(id: String, title: String, otherLanguage: String) = SearchEntry(
        source = SearchSource.Settings,
        id = "system-setting:$id",
        title = title,
        subtitle = "Settings",
        fields = listOf(SearchField("wireless", FieldRole.Other), SearchField(otherLanguage, FieldRole.Shown)),
    )

    private fun withSettingsApp() {
        index.value = indexOf(listOf(calendar, mail, settingsApp))
        shortcuts.put(
            settingsApp,
            // The Settings app writes its label with a non-breaking hyphen.
            ShortcutRecord("wifi", "Wi\u2011Fi", null),
            ShortcutRecord("bluetooth", "bluetooth", "Bluetooth"),
            ShortcutRecord("battery", "Battery", null),
            ShortcutRecord("wireless", "Wireless debugging", null),
        )
    }

    @Test
    fun `a settings app shortcut to a page the settings block offers is left out`() = runTest {
        withSettingsApp()
        val provider = provider(offeredPages())

        assertTrue(provider.rows("wifi").isEmpty())
        assertTrue(provider.rows("bluetooth").isEmpty())
    }

    @Test
    fun `a settings app shortcut to a page the settings block does not offer stays`() = runTest {
        withSettingsApp()
        val provider = provider(offeredPages())

        assertEquals(listOf("Battery"), provider.titles("battery"))
        // A synonym of a page is not its name, so a shortcut called by it is a different screen.
        assertEquals(listOf("Wireless debugging"), provider.titles("wireless"))
    }

    @Test
    fun `another app's shortcut that shares a settings page's name stays`() = runTest {
        shortcuts.put(mail, ShortcutRecord("wifi", "Wi-Fi", "Wi-Fi calling"))

        assertEquals(listOf("Wi-Fi"), provider(offeredPages()).titles("wifi"))
    }

    @Test
    fun `without a settings app nothing is left out`() = runTest {
        withSettingsApp()

        assertEquals(listOf("Wi\u2011Fi"), provider(SettingPageShortcuts.None).titles("wifi"))
    }

    @Test
    fun `shortcuts of other apps need the home role, so without it nothing is read and nothing is found`() = runTest {
        shortcuts.host = false

        assertTrue(provider().rows("new").isEmpty())
        assertTrue(shortcuts.read.isEmpty())
    }

    @Test
    fun `a shortcut is found by its short label and by its long one`() = runTest {
        assertEquals(listOf("New event"), provider().titles("new"))
        assertEquals(listOf("Search"), provider().titles("your"))
        assertEquals(listOf("Compose"), provider().titles("comp"))
    }

    @Test
    fun `the same text finds the shortcuts of every app in the index`() = runTest {
        shortcuts.put(calendar, ShortcutRecord("new-note", "New note", null))
        shortcuts.put(mail, ShortcutRecord("new-message", "New message", null))

        assertEquals(listOf("New note", "New message"), provider().titles("new"))
    }

    @Test
    fun `a row shows the app that owns the shortcut and the id that starts it`() = runTest {
        val row = provider().rows("comp").single()

        assertEquals("Mail", row.entry.subtitle)
        assertEquals(UsageKind.Shortcut, row.entry.usageKey?.kind)
        assertEquals(ShortcutId(0, "com.example.mail", "compose"), ShortcutId.parse(row.entry.id))
    }

    @Test
    fun `a shortcut without a label is left out`() = runTest {
        assertTrue(provider().rows("nameless").isEmpty())
    }

    @Test
    fun `an app that gives no shortcuts leaves the others in the results`() = runTest {
        shortcuts.put(mail, ShortcutRecord("new-message", "New message", null))
        shortcuts.refuse(mail)

        assertEquals(listOf("New event"), provider().titles("new"))
    }

    @Test
    fun `a listed PWA is found once, by its custom label and by its own`() = runTest {
        val browser = app("Browser", "com.example.browser")
        index.value = indexOf(listOf(browser))
        withProfiles(AppProfile(serial = 0, kind = ProfileKind.Personal, isPaused = false))
        shortcuts.put(browser, ShortcutRecord("pwa-1", "News", "Example News"))
        val key = ShortcutKey("com.example.browser", "pwa-1", StoredProfileKind.Personal)
        val provider = listedProvider(
            listed = listOf(key),
            labels = listOf(CustomLabel(LibraryTarget.Shortcut(key), "Morning paper")),
        )
        val rows = provider.rows("morning")
        assertEquals(listOf("Morning paper"), rows.map { it.entry.title })
        assertEquals("Browser", rows.single().entry.subtitle)
        // The pinned read of the browser package gives the same shortcut; it is not found twice,
        // and its own label still finds the one row.
        assertEquals(listOf("Morning paper"), provider.titles("example"))
    }

    @Test
    fun `a listed PWA whose owner has no entry is still found`() = runTest {
        index.value = indexOf(listOf(mail))
        withProfiles(AppProfile(serial = 0, kind = ProfileKind.Personal, isPaused = false))
        shortcuts.putPackage("com.example.browser", ShortcutRecord("pwa-1", "News", null))
        val key = ShortcutKey("com.example.browser", "pwa-1", StoredProfileKind.Personal)
        val rows = listedProvider(listOf(key)).rows("news")
        assertEquals(listOf("News"), rows.map { it.entry.title })
        assertEquals(null, rows.single().entry.subtitle)
    }

    @Test
    fun `a work listed PWA is found in a clone profile`() = runTest {
        index.value = indexOf(listOf(mail))
        withProfiles(
            AppProfile(serial = 10, kind = ProfileKind.Work, isPaused = false),
            AppProfile(serial = 12, kind = ProfileKind.Clone, isPaused = false),
        )
        shortcuts.putSerial("com.example.browser", 12, ShortcutRecord("pwa-1", "News", null))
        val key = ShortcutKey("com.example.browser", "pwa-1", StoredProfileKind.Work)
        val rows = listedProvider(listOf(key)).rows("news")
        assertEquals(listOf("News"), rows.map { it.entry.title })
        assertEquals(ShortcutId(12, "com.example.browser", "pwa-1"), ShortcutId.parse(rows.single().entry.id))
    }

    @Test
    fun `a private listed key is never searched or read`() = runTest {
        index.value = indexOf(listOf(mail))
        withProfiles(AppProfile(serial = 0, kind = ProfileKind.Personal, isPaused = false))
        val key = ShortcutKey("com.example.secret", "pwa-1", StoredProfileKind.Private)
        assertTrue(listedProvider(listOf(key)).rows("news").isEmpty())
        assertTrue("com.example.secret" !in shortcuts.read)
    }

    @Test
    fun `a private space shortcut is not searched`() = runTest {
        assertTrue(provider().rows("secret").isEmpty())
    }

    private fun app(label: String, packageName: String, profile: ProfileKind = ProfileKind.Personal) = AppEntry(
        id = AppEntryId(packageName, "Main", if (profile == ProfileKind.Work) 10 else 0),
        label = label,
        profileKind = profile,
        section = label.take(1),
    )

    private companion object {
        const val SETTINGS_PACKAGE = "com.android.settings"
    }

    private fun indexOf(apps: List<AppEntry>, privateSpace: PrivateSpace? = null) = AppIndex(
        status = AppIndexStatus.Ready,
        sections = listOf(AppSection("A", apps)),
        profiles = emptyList(),
        canPauseProfiles = true,
        privateSpace = privateSpace,
    )
}

/** The rows a provider answers with, matched and ranked as search ranks them. */
private suspend fun ShortcutsProvider.rows(text: String): List<EntryResult> =
    search(SearchQuery(text, withTransliteration)).first().map { it as EntryResult }

private suspend fun ShortcutsProvider.titles(text: String): List<String> = rows(text).map { it.entry.title }

/** Shortcuts a test scripts per package, and which packages refuse. */
private class FakeShortcutSource(var host: Boolean) : ShortcutSource {
    private val byPackage = HashMap<String, List<ShortcutRecord>>()
    private val byPackageSerial = HashMap<Pair<String, Long>, List<ShortcutRecord>>()
    private val refusing = HashSet<String>()
    val read = mutableListOf<String>()

    fun put(app: AppEntry, vararg records: ShortcutRecord) {
        byPackage[app.id.packageName] = records.toList()
    }

    fun putPackage(packageName: String, vararg records: ShortcutRecord) {
        byPackage[packageName] = records.toList()
    }

    fun putSerial(packageName: String, profileSerial: Long, vararg records: ShortcutRecord) {
        byPackageSerial[packageName to profileSerial] = records.toList()
    }

    fun refuse(app: AppEntry) {
        refusing += app.id.packageName
    }

    override fun isHost(): Boolean = host

    override fun read(packageName: String, profileSerial: Long): List<ShortcutRecord> {
        read += packageName
        if (packageName in refusing) return emptyList()
        return byPackageSerial[packageName to profileSerial] ?: byPackage[packageName].orEmpty()
    }
}
