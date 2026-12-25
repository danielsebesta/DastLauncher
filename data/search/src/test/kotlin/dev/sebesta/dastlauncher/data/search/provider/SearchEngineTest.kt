package dev.sebesta.dastlauncher.data.search.provider

import dev.sebesta.dastlauncher.data.search.CommandResult
import dev.sebesta.dastlauncher.data.search.DefaultSearchEngine
import dev.sebesta.dastlauncher.data.search.EntryResult
import dev.sebesta.dastlauncher.data.search.HiddenLevel
import dev.sebesta.dastlauncher.data.search.SearchProvider
import dev.sebesta.dastlauncher.data.search.SearchResponse
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.WebResult
import dev.sebesta.dastlauncher.data.search.apps.PrivateSpaceSearchEntry
import dev.sebesta.dastlauncher.data.search.command.SearchCommand
import dev.sebesta.dastlauncher.data.search.match.MatchTier
import dev.sebesta.dastlauncher.data.search.rank.EntryIndexer
import dev.sebesta.dastlauncher.data.search.support.FakeAppProvider
import dev.sebesta.dastlauncher.data.search.support.ScriptedProvider
import dev.sebesta.dastlauncher.data.search.support.TestApp
import dev.sebesta.dastlauncher.data.search.support.answerAfter
import dev.sebesta.dastlauncher.data.search.support.czech
import dev.sebesta.dastlauncher.data.search.support.entryResult
import dev.sebesta.dastlauncher.data.search.support.withTransliteration
import dev.sebesta.dastlauncher.data.search.typed.WebEngine
import dev.sebesta.dastlauncher.data.usage.InMemoryUsageStore
import dev.sebesta.dastlauncher.data.usage.ProfileKind
import dev.sebesta.dastlauncher.data.usage.UsageKey
import dev.sebesta.dastlauncher.data.usage.UsageKind
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.Collator

@OptIn(ExperimentalCoroutinesApi::class)
class SearchEngineTest {
    private fun engine(vararg providers: SearchProvider) =
        DefaultSearchEngine(providers.toList(), withTransliteration)

    private fun SearchResponse.titles(source: SearchSource) =
        blocks.firstOrNull { it.source == source }?.results?.map { (it as EntryResult).entry.title }.orEmpty()

    private val apps = FakeAppProvider(listOf(TestApp("Chrome"), TestApp("Chess"), TestApp("Camera")))

    @Test
    fun `an app search answers and completes`() = runTest {
        val response = engine(apps).search("ch").first { it.isComplete }
        assertEquals(listOf("Chess", "Chrome"), response.titles(SearchSource.Apps))
        assertEquals("Chess", (response.bestMatch as EntryResult).entry.title)
        assertTrue(response.isBestMatchFinal)
    }

    @Test
    fun `blocks come in the fixed order whatever order the sources answer in`() = runTest {
        val slowApps = ScriptedProvider(SearchSource.Apps) {
            delay(50)
            emit(listOf(entryResult(SearchSource.Apps, "Maps")))
        }
        val settings = answerAfter(SearchSource.Settings, 0, "Maps settings")
        val contacts = answerAfter(SearchSource.Contacts, 10, "Maps Novák")
        val response = engine(contacts, settings, slowApps).search("maps").first { it.isComplete }
        assertEquals(
            listOf(SearchSource.Apps, SearchSource.Settings, SearchSource.Contacts),
            response.blocks.map { it.source },
        )
    }

    @Test
    fun `a provider that throws contributes nothing and breaks nothing`() = runTest {
        val broken = ScriptedProvider(SearchSource.Shortcuts) { error("boom") }
        val brokenLater = ScriptedProvider(SearchSource.Settings) {
            emit(listOf(entryResult(SearchSource.Settings, "Chrome settings")))
            throw IllegalStateException("late boom")
        }
        val response = engine(apps, broken, brokenLater).search("ch").first { it.isComplete }
        assertEquals(listOf("Chess", "Chrome"), response.titles(SearchSource.Apps))
        assertTrue(response.blocks.none { it.source == SearchSource.Shortcuts })
    }

    @Test
    fun `a provider that never answers times out and the others are unaffected`() = runTest {
        val silent = ScriptedProvider(SearchSource.Contacts) { awaitCancellation() }
        val seen = mutableListOf<SearchResponse>()
        val job = engine(apps, silent).search("ch").onEach { seen += it }.launchIn(this)
        delay(100)
        assertEquals(listOf("Chess", "Chrome"), seen.last().titles(SearchSource.Apps))
        assertFalse(seen.last().isComplete)
        delay(1_500)
        assertTrue(seen.last().isComplete)
        assertEquals(1_600L, currentTime)
        job.cancel()
    }

    @Test
    fun `an answer later than the timeout is ignored`() = runTest {
        val late = answerAfter(SearchSource.Contacts, 2_000, "Chris Late")
        val seen = mutableListOf<SearchResponse>()
        val job = engine(apps, late).search("ch").onEach { seen += it }.launchIn(this)
        delay(5_000)
        assertTrue(seen.last().isComplete)
        assertTrue(seen.none { response -> response.blocks.any { it.source == SearchSource.Contacts } })
        job.cancel()
    }

    @Test
    fun `a new text cancels the previous run and its results are never shown`() = runTest {
        val echo = ScriptedProvider(SearchSource.Contacts) { query ->
            delay(500)
            emit(listOf(entryResult(SearchSource.Contacts, "echo ${query.text}")))
        }
        val engine = engine(apps, echo)
        val texts = MutableStateFlow("ch")
        val seen = mutableListOf<SearchResponse>()
        val job = engine.search(texts).onEach { seen += it }.launchIn(this)
        delay(100)
        texts.value = "cam"
        delay(2_000)
        assertTrue(seen.none { it.text == "ch" && it.blocks.any { block -> block.source == SearchSource.Contacts } })
        assertEquals(listOf("echo cam"), seen.last().titles(SearchSource.Contacts))
        assertEquals("cam", seen.last().text)
        job.cancel()
    }

    @Test
    fun `sources are asked only once the text is long enough`() = runTest {
        val asked = mutableListOf<SearchSource>()
        fun recording(source: SearchSource) = ScriptedProvider(source) { asked += source }
        val all = SearchSource.entries.map(::recording)
        engine(*all.toTypedArray()).search("a").first { it.isComplete }
        assertEquals(
            listOf(
                SearchSource.Apps,
                SearchSource.Tools,
                SearchSource.TypedValues,
                SearchSource.Web,
            ),
            asked,
        )
        asked.clear()
        engine(*all.toTypedArray()).search("abc").first { it.isComplete }
        assertEquals(SearchSource.entries - SearchSource.Commands, asked)
    }

    @Test
    fun `the commands are asked about slash text only, a lone slash included`() = runTest {
        val asked = mutableListOf<SearchSource>()
        val commands = ScriptedProvider(SearchSource.Commands) { asked += SearchSource.Commands }
        engine(commands).search("/").first { it.isComplete }
        assertEquals(listOf(SearchSource.Commands), asked)
    }

    @Test
    fun `blank text asks nobody`() = runTest {
        val asked = mutableListOf<String>()
        val spy = ScriptedProvider(SearchSource.Apps) { asked += it.text }
        val response = engine(spy).search("   ").first { it.isComplete }
        assertTrue(asked.isEmpty())
        assertTrue(response.blocks.isEmpty())
        assertNull(response.bestMatch)
    }

    @Test
    fun `text with no letters or digits finds no app`() = runTest {
        val response = engine(apps).search("--").first { it.isComplete }
        assertTrue(response.blocks.isEmpty())
    }

    @Test
    fun `a late streaming answer does not move instant rows`() = runTest {
        val contacts = answerAfter(SearchSource.Contacts, 200, "Chris Novák")
        val seen = mutableListOf<SearchResponse>()
        val job = engine(apps, contacts).search("ch").onEach { seen += it }.launchIn(this)
        delay(1_000)
        val before = seen.first { it.blocks.none { block -> block.source == SearchSource.Contacts } }
        val after = seen.last()
        assertEquals(before.blocks.first { it.source == SearchSource.Apps }, after.blocks.first())
        assertEquals(SearchSource.Contacts, after.blocks.last().source)
        job.cancel()
    }

    @Test
    fun `an app with a strong match is the best match over a contact`() = runTest {
        val petrol = FakeAppProvider(listOf(TestApp("Petrol")))
        val contacts = answerAfter(SearchSource.Contacts, 10, "Petr Novák")
        val responses = mutableListOf<SearchResponse>()
        val job = engine(petrol, contacts).search("petr").onEach { responses += it }.launchIn(this)
        delay(1_000)
        assertEquals("Petrol", (responses.first().bestMatch as EntryResult).entry.title)
        assertTrue(responses.first().isBestMatchFinal)
        assertEquals("Petrol", (responses.last().bestMatch as EntryResult).entry.title)
        job.cancel()
    }

    @Test
    fun `the first shown app is the best match also when the text is inside its name`() = runTest {
        val revanced = FakeAppProvider(listOf(TestApp("ReVanced")))
        val contacts = answerAfter(SearchSource.Contacts, 100, "Eva Malá")
        val responses = mutableListOf<SearchResponse>()
        val job = engine(revanced, contacts).search("eva").onEach { responses += it }.launchIn(this)
        delay(1_000)
        assertTrue(responses.all { (it.bestMatch as EntryResult).entry.title == "ReVanced" && it.isBestMatchFinal })
        job.cancel()
    }

    @Test
    fun `an app found through a typo waits for the contacts and a strong contact wins`() = runTest {
        val contacts = answerAfter(SearchSource.Contacts, 100, "Evva Malá")
        val responses = mutableListOf<SearchResponse>()
        val job = engine(misspelled, contacts).search("evva").onEach { responses += it }.launchIn(this)
        delay(60)
        assertNull(responses.last().bestMatch)
        assertFalse(responses.last().isBestMatchFinal)
        delay(100)
        assertEquals("Evva Malá", (responses.last().bestMatch as EntryResult).entry.title)
        assertTrue(responses.last().isBestMatchFinal)
        job.cancel()
    }

    @Test
    fun `the wait for streaming sources ends after 300 ms`() = runTest {
        val slow = answerAfter(SearchSource.Contacts, 1_000, "Evva Malá")
        val responses = mutableListOf<SearchResponse>()
        val job = engine(misspelled, slow).search("evva").onEach { responses += it }.launchIn(this)
        delay(299)
        assertFalse(responses.last().isBestMatchFinal)
        delay(2)
        assertEquals("Evka", (responses.last().bestMatch as EntryResult).entry.title)
        assertTrue(responses.last().isBestMatchFinal)
        delay(2_000)
        assertEquals("Evka", (responses.last().bestMatch as EntryResult).entry.title)
        job.cancel()
    }

    @Test
    fun `sources that answer within a moment arrive as one state`() = runTest {
        val shortcuts = answerAfter(SearchSource.Shortcuts, 5, "Chat with Eva")
        val settings = answerAfter(SearchSource.Settings, 15, "Charging")
        val contacts = answerAfter(SearchSource.Contacts, 30, "Chris Novák")
        val responses = mutableListOf<SearchResponse>()
        val job = engine(contacts, settings, apps, shortcuts).search("ch").onEach { responses += it }.launchIn(this)
        delay(2_000)
        assertEquals(4, responses.single().blocks.size)
        assertTrue(responses.single().isComplete)
        job.cancel()
    }

    @Test
    fun `a source that is still loading holds the apps back for a moment only and then follows them`() = runTest {
        val shortcuts = answerAfter(SearchSource.Shortcuts, 400, "Chat with Eva")
        val responses = mutableListOf<Pair<Long, SearchResponse>>()
        val job = engine(apps, shortcuts).search("ch").onEach { responses += currentTime to it }.launchIn(this)
        delay(2_000)
        assertEquals(listOf(50L, 400L), responses.map { it.first })
        assertEquals(responses.first().second.blocks.single(), responses.last().second.blocks.first())
        job.cancel()
    }

    @Test
    fun `slow apps are waited for so that nothing takes their place`() = runTest {
        val slowApps = answerAfter(SearchSource.Apps, 120, "Charm")
        val settings = answerAfter(SearchSource.Settings, 0, "Charging")
        val responses = mutableListOf<Pair<Long, SearchResponse>>()
        val job = engine(slowApps, settings).search("ch").onEach { responses += currentTime to it }.launchIn(this)
        delay(2_000)
        assertEquals(listOf(120L), responses.map { it.first })
        job.cancel()
    }

    private val misspelled = FakeAppProvider(listOf(TestApp("Evka")))

    @Test
    fun `an app that arrives late does not change a decided best match`() = runTest {
        val appsLate = ScriptedProvider(SearchSource.Apps) {
            delay(100)
            emit(listOf(entryResult(SearchSource.Apps, "Maps", tier = MatchTier.Exact)))
        }
        val tool = ScriptedProvider(SearchSource.Tools) {
            emit(listOf(entryResult(SearchSource.Tools, "calc")))
        }
        val responses = mutableListOf<SearchResponse>()
        val job = engine(appsLate, tool).search("maps").onEach { responses += it }.launchIn(this)
        delay(500)
        assertEquals("Maps", (responses.last().bestMatch as EntryResult).entry.title)
        assertNotNull(responses.last().bestMatch)
        job.cancel()
    }

    @Test
    fun `nothing matching leaves the web chip as the best match`() = runTest {
        val web = ScriptedProvider(SearchSource.Web) {
            emit(listOf(WebResult(WebEngine.Defaults[0], "https://duckduckgo.com/?q=zzzz")))
        }
        val response = engine(apps, web).search("zzzz").first { it.isComplete }
        assertTrue(response.blocks.isEmpty())
        assertEquals(SearchSource.Web, response.bestMatch?.source)
        assertEquals(1, response.chips.size)
    }

    @Test
    fun `a locked profile yields no results and unlocking brings them back`() = runTest {
        val access = MutableStateFlow(setOf(ProfileKind.Personal, ProfileKind.Work))
        val provider = FakeAppProvider(
            listOf(TestApp("Vault", profile = ProfileKind.Private), TestApp("Valve")),
            profileAccess = ProfileAccess { access },
        )
        val responses = mutableListOf<SearchResponse>()
        val job = engine(provider).search("va").onEach { responses += it }.launchIn(this)
        delay(10)
        assertEquals(listOf("Valve"), responses.last().titles(SearchSource.Apps))
        access.value = ProfileKind.entries.toSet()
        delay(10)
        assertEquals(listOf("Valve", "Vault").sorted(), responses.last().titles(SearchSource.Apps).sorted())
        job.cancel()
    }

    @Test
    fun `locking while search is open removes the rows at once and decides the best match again`() = runTest {
        val access = MutableStateFlow(ProfileKind.entries.toSet())
        val provider = FakeAppProvider(
            listOf(TestApp("Vault", profile = ProfileKind.Private), TestApp("Valley")),
            profileAccess = ProfileAccess { access },
        )
        val responses = mutableListOf<SearchResponse>()
        val job = engine(provider).search("vaul").onEach { responses += it }.launchIn(this)
        delay(10)
        assertEquals("Vault", (responses.last().bestMatch as EntryResult).entry.title)
        access.value = setOf(ProfileKind.Personal, ProfileKind.Work)
        delay(10)
        assertTrue(responses.last().blocks.isEmpty())
        assertTrue(responses.last().bestMatch?.source != SearchSource.Apps)
        job.cancel()
    }

    @Test
    fun `an app hidden as never cannot be found by its exact name`() = runTest {
        val provider = FakeAppProvider(listOf(TestApp("Tinder", hidden = HiddenLevel.Never), TestApp("Tinderbox")))
        val response = engine(provider).search("tinder").first { it.isComplete }
        assertEquals(listOf("Tinderbox"), response.titles(SearchSource.Apps))
    }

    @Test
    fun `a search-only app is found`() = runTest {
        val provider = FakeAppProvider(listOf(TestApp("George", hidden = HiddenLevel.SearchOnly)))
        val response = engine(provider).search("geo").first { it.isComplete }
        assertEquals(listOf("George"), response.titles(SearchSource.Apps))
        assertEquals(HiddenLevel.SearchOnly, (response.blocks.single().results.single() as EntryResult).entry.hidden)
    }

    @Test
    fun `opening an app raises it above an equal one in the next search`() = runTest {
        val usage = InMemoryUsageStore(clock = { 0L })
        val provider = FakeAppProvider(listOf(TestApp("Waze"), TestApp("Wallet"), TestApp("Warp")), usage)
        val first = engine(provider).search("wa").first { it.isComplete }
        assertEquals(listOf("Warp", "Waze", "Wallet").sorted().size, first.titles(SearchSource.Apps).size)
        val wallet = provider.entries.value.first { it.title == "Wallet" }
        usage.recordOpen(wallet.usageKey!!)
        val second = engine(provider).search("wa").first { it.isComplete }
        assertEquals("Wallet", second.titles(SearchSource.Apps).first())
        assertEquals(first.titles(SearchSource.Apps).toSet(), second.titles(SearchSource.Apps).toSet())
        assertEquals(UsageKey(UsageKind.App, wallet.id, ProfileKind.Personal), wallet.usageKey)
    }

    @Test
    fun `a query that names a command gets its row first and as the best match`() = runTest {
        val response = engine(CommandProvider(), apps).search("/settings").first { it.isComplete }
        assertEquals(SearchSource.Commands, response.blocks.single().source)
        assertEquals(CommandResult(SearchCommand.OpenSettings), response.blocks.single().results.single())
        assertEquals(SearchSource.Commands, response.bestMatch?.source)
        assertTrue(response.isBestMatchFinal)
    }

    @Test
    fun `a slash query that names no command gets no command row`() = runTest {
        val response = engine(CommandProvider(), apps).search("/unknown").first { it.isComplete }
        assertTrue(response.blocks.none { it.source == SearchSource.Commands })
        assertTrue(response.bestMatch?.source != SearchSource.Commands)
    }

    @Test
    fun `a lone slash lists every command and none of them is the best match`() = runTest {
        val response = engine(CommandProvider(), apps).search("/").first { it.isComplete }
        val commands = response.blocks.single { it.source == SearchSource.Commands }
        assertEquals(SearchCommand.entries.map { CommandResult(it, exact = false) }, commands.shown)
        assertTrue(response.bestMatch?.source != SearchSource.Commands)
    }

    @Test
    fun `a query without a slash gets no command row`() = runTest {
        val response = engine(CommandProvider(), apps).search("settings").first { it.isComplete }
        assertTrue(response.blocks.none { it.source == SearchSource.Commands })
    }

    @Test
    fun `the synthetic private space entry matches its name in either language`() = runTest {
        val entry = PrivateSpaceSearchEntry.entry(
            PrivateSpaceSearchEntry.ID_SETUP,
            "Private space",
            "Soukromý prostor",
        )
        val provider = EntrySearchProvider(
            SearchSource.Apps,
            flowOf(listOf(entry)),
            InMemoryUsageStore(),
            EntryIndexer(withTransliteration, Collator.getInstance(czech)::compare),
            dispatcher = Dispatchers.Unconfined,
        )

        val english = engine(provider).search("private space").first { it.isComplete }
        assertEquals(listOf("Private space"), english.titles(SearchSource.Apps))
        val czech = engine(provider).search("soukromý").first { it.isComplete }
        assertEquals(listOf("Private space"), czech.titles(SearchSource.Apps))
    }

    @Test
    fun `flows that finish let the run finish`() = runTest {
        val done = CompletableDeferred<Unit>()
        val finite = ScriptedProvider(SearchSource.Settings) {
            emit(listOf(entryResult(SearchSource.Settings, "Wi-Fi")))
            done.complete(Unit)
        }
        engine(finite).search("wi").first { it.isComplete }
        done.await()
    }
}
