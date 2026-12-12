package dev.sebesta.dastlauncher.data.apps

import dev.sebesta.dastlauncher.core.model.ProfileKind
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Locale

/** The examples table of docs/specs/app-index-and-profiles.md, section "Labels, sorting and sections". */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29, 37])
class SortingExamplesTest {
    private class Example(val row: Int, val languages: String, val name: String, val section: String)

    private val examples = listOf(
        Example(1, "cs", "Calendar", "C"),
        Example(2, "cs", "Cvičení", "C"),
        Example(3, "cs", "Чат", "Č"),
        Example(4, "cs", "Čtečka", "Č"),
        Example(5, "cs", "Ďumbier", "D"),
        Example(6, "cs", "Hry", "H"),
        Example(7, "cs", "Chat", "Ch"),
        Example(8, "cs", "Instagram", "I"),
        Example(9, "cs", "Mail 2", "M"),
        Example(10, "cs", "Mail 10", "M"),
        Example(11, "cs", "Řidič", "Ř"),
        Example(12, "cs", "Spotify", "S"),
        Example(13, "cs", "Šachy", "Š"),
        Example(14, "cs", "Úložiště", "U"),
        Example(15, "cs", "Uložto", "U"),
        Example(16, "cs", "ВКонтакте", "V"),
        Example(17, "cs", "Zprávy", "Z"),
        Example(18, "cs", "Žabka", "Ž"),
        Example(19, "cs", "😀 Emoji", "#"),
        Example(20, "cs", "1Password", "#"),
        // Row 21, framed by the neighbours the spec names: after Ž, before #.
        Example(0, "cs,ru", "Žabka", "Ž"),
        Example(21, "cs,ru", "Чат", "Ч"),
        Example(0, "cs,ru", "1Password", "#"),
        Example(22, "en", "Яндекс", "A"),
        Example(23, "en", "Calendar", "C"),
        Example(24, "en", "Chat", "C"),
        Example(25, "en", "Čtečka", "C"),
        Example(26, "en", "eBay", "E"),
        Example(27, "en", "メルカリ", "M"),
        Example(28, "en", "Šachy", "S"),
        Example(29, "en", "微信", "W"),
        Example(30, "ru", "ВКонтакте", "В"),
        Example(31, "ru", "Госуслуги", "Г"),
        Example(32, "ru", "Ёлка", "Е"),
        Example(33, "ru", "Яндекс", "Я"),
        Example(34, "ru", "Čtečka", "C"),
        Example(35, "ru", "Ελληνικά", "E"),
        Example(36, "ru", "2ГИС", "#"),
    )

    @Test
    fun examplesSortAndFileAsTheSpecSays() {
        examples.groupBy { it.languages }.forEach { (languages, rows) ->
            val locales = languages.split(",").map(Locale::forLanguageTag)
            // Listed in reverse, so the order cannot come from the input.
            val listed = rows.reversed().mapIndexed { i, row -> activity("app.$i", row.name) }
            val index = AppIndexBuilder(
                LabelCollation(locales),
                LaunchMarks(firstRunAt = 0),
                now = 0,
                ownPackageName = "dev.sebesta.dastlauncher",
            )
                .build(listOf(personal), mapOf(personal.serial to listed), isHomeApp = true)

            assertEquals(
                "Order and sections for $languages",
                rows.map { "${it.row}: ${it.name} -> ${it.section}" },
                index.entries.map { entry ->
                    "${rows.first { it.name == entry.label }.row}: ${entry.label} -> ${entry.section}"
                },
            )
            assertEquals(
                "One section per letter for $languages",
                rows.map { it.section }.distinct(),
                index.sections.map { it.label },
            )
        }
    }

    private companion object {
        val personal = PlatformProfile(serial = 0, kind = ProfileKind.Personal, isQuietModeEnabled = false)

        fun activity(packageName: String, label: String) =
            PlatformActivity(packageName, "$packageName.Main", label, firstInstallTime = 0)
    }
}
