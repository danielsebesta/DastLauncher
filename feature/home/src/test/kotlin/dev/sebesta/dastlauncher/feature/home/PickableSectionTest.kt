package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import org.junit.Assert.assertEquals
import org.junit.Test

class PickableSectionTest {
    private val cafe = PreviewData.entry("Čajovna", "Č")
    private val chat = PreviewData.entry("Chat", "C")
    private val diary = PreviewData.entry("Diary", "D", ProfileKind.Private, PreviewData.PRIVATE_SERIAL)
    private val sections = listOf(cafe, chat, diary).map { AppSection(it.section, listOf(it)) }

    private fun labels(query: String) = sections.pickableApps(query).flatMap { it.apps }.map { it.label }

    @Test
    fun `every app of the list can be picked except a private one`() {
        assertEquals(listOf("Čajovna", "Chat"), labels(query = ""))
    }

    @Test
    fun `the search ignores accents and case and drops empty sections`() {
        assertEquals(listOf("Čajovna"), labels(query = " caj "))
        assertEquals(1, sections.pickableApps("caj").size)
        assertEquals(emptyList<String>(), labels(query = "zzz"))
    }
}
