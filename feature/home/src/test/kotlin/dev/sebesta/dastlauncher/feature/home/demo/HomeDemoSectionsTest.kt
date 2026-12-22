package dev.sebesta.dastlauncher.feature.home.demo

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.AppIndexStatus
import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.core.model.ProfileKind
import org.junit.Assert.assertEquals
import org.junit.Test

class HomeDemoSectionsTest {
    private fun app(label: String, kind: ProfileKind = ProfileKind.Personal, level: HiddenLevel = HiddenLevel.Shown) =
        AppEntry(AppEntryId("com.$label", "Main", 0), label, kind, label.take(1), hiddenLevel = level)

    private fun index(vararg sections: AppSection) =
        AppIndex.Loading.copy(status = AppIndexStatus.Ready, sections = sections.toList())

    @Test
    fun hiddenAndWorkAppsNeverShowUp() {
        val shown = HomeDemoSections.of(
            index(
                AppSection("A", listOf(app("Alarm"), app("Agenda", level = HiddenLevel.entries.last()))),
                AppSection("W", listOf(app("Work", kind = ProfileKind.Work))),
            ),
        )

        assertEquals(listOf("A"), shown.map { it.label })
        assertEquals(listOf("Alarm"), shown.single().apps.map { it.label })
    }

    @Test
    fun aLongAlphabetIsThinnedOutFromEndToEnd() {
        val all = ('A'..'Z').map { AppSection(it.toString(), listOf(app("$it"))) }

        val shown = HomeDemoSections.of(index(*all.toTypedArray())).map { it.label }

        assertEquals(HomeDemoSections.MAX_SECTIONS, shown.distinct().size)
        assertEquals("A", shown.first())
        assertEquals("Z", shown.last())
    }

    @Test
    fun aPhoneWithoutAppsStillGetsLetters() {
        assertEquals(HomeDemoSections.Letters, HomeDemoSections.of(index()))
    }
}
