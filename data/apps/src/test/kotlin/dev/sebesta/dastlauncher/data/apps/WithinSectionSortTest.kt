package dev.sebesta.dastlauncher.data.apps

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.ProfileKind
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.text.Collator
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class WithinSectionSortTest {
    private val czech: Collator = Collator.getInstance(Locale.forLanguageTag("cs"))

    @Test
    fun `alphabetical mode ignores scores and uses the given collation`() {
        val chat = entry("org.chat", "Chat")
        val hry = entry("org.hry", "Hry")
        val scores = mapOf(chat.id to 100.0, hry.id to 0.0)

        val sorted = sortWithinSection(
            listOf(chat, hry),
            WithinSectionSortMode.Alphabetical,
            scoreOf = { scores[it.id] ?: 0.0 },
            labelComparator = czech,
        )

        // In Czech "Ch" is a letter after "H", so Hry comes before Chat (in English Chat would come first).
        assertEquals(listOf(hry, chat), sorted)
    }

    @Test
    fun `usage mode puts the highest score first`() {
        val alpha = entry("org.alpha", "Alpha")
        val beta = entry("org.beta", "Beta")
        val gamma = entry("org.gamma", "Gamma")
        val scores = mapOf(alpha.id to 1.0, beta.id to 9.0, gamma.id to 4.0)

        val sorted = sortWithinSection(
            listOf(alpha, beta, gamma),
            WithinSectionSortMode.Usage,
            scoreOf = { scores[it.id] ?: 0.0 },
            labelComparator = czech,
        )

        assertEquals(listOf(beta, gamma, alpha), sorted)
    }

    @Test
    fun `usage ties keep the Czech alphabetical order`() {
        val chat = entry("org.chat", "Chat")
        val hry = entry("org.hry", "Hry")
        val cervena = entry("org.cervena", "Červená")
        val scores = mapOf(chat.id to 2.0, hry.id to 2.0, cervena.id to 2.0)

        val sorted = sortWithinSection(
            listOf(chat, cervena, hry),
            WithinSectionSortMode.Usage,
            scoreOf = { scores[it.id] ?: 0.0 },
            labelComparator = czech,
        )

        assertEquals(listOf(cervena, hry, chat), sorted)
    }

    @Test
    fun `unused apps follow used ones and stay alphabetical`() {
        val beta = entry("org.beta", "Beta")
        val alpha = entry("org.alpha", "Alpha")
        val used = entry("org.used", "Zebra")

        val sorted = sortWithinSection(
            listOf(beta, used, alpha),
            WithinSectionSortMode.Usage,
            scoreOf = { if (it == used) 1.0 else 0.0 },
            labelComparator = czech,
        )

        assertEquals(listOf(used, alpha, beta), sorted)
    }

    @Test
    fun `identical labels fall back to profile then package`() {
        val work = entry("org.aaa", "Same", ProfileKind.Work, profileSerial = 10)
        val personalB = entry("org.bbb", "Same", ProfileKind.Personal, profileSerial = 0)
        val personalA = entry("org.aaa", "Same", ProfileKind.Personal, profileSerial = 0)

        val sorted = sortWithinSection(
            listOf(work, personalB, personalA),
            WithinSectionSortMode.Alphabetical,
            labelComparator = czech,
        )

        assertEquals(listOf(personalA, personalB, work), sorted)
    }

    @Test
    fun `sorting does not mutate the input`() {
        val beta = entry("org.beta", "Beta")
        val alpha = entry("org.alpha", "Alpha")
        val input = listOf(beta, alpha)

        val sorted = sortWithinSection(input, WithinSectionSortMode.Alphabetical, labelComparator = czech)

        assertEquals(listOf(beta, alpha), input)
        assertEquals(listOf(alpha, beta), sorted)
    }

    @Test
    fun `the two argument form sorts alphabetically`() {
        val beta = entry("org.beta", "Beta")
        val alpha = entry("org.alpha", "Alpha")

        assertEquals(
            listOf(alpha, beta),
            sortWithinSection(listOf(beta, alpha), WithinSectionSortMode.Alphabetical),
        )
    }

    private fun entry(
        packageName: String,
        label: String,
        profileKind: ProfileKind = ProfileKind.Personal,
        profileSerial: Long = 0,
    ) = AppEntry(
        id = AppEntryId(packageName, "$packageName.Main", profileSerial),
        label = label,
        profileKind = profileKind,
        section = "X",
    )
}
