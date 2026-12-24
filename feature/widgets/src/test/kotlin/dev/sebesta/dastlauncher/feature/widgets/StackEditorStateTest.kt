package dev.sebesta.dastlauncher.feature.widgets

import dev.sebesta.dastlauncher.data.widgets.WidgetSurface
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetStackRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class StackEditorStateTest {
    private val weather = placement(uuid = "weather")
    private val agenda = placement(uuid = "agenda")
    private val notes = placement(uuid = "notes")
    private val clock = placement(uuid = "clock").copy(replacesClock = true)
    private val all = listOf(weather, agenda, notes, clock)

    private fun stack(vararg members: String) = WidgetStackRecord(
        id = "s",
        surface = WidgetSurface.HomeInline,
        sortOrder = 0,
        selectedPage = 0,
        memberUuids = members.toList(),
    )

    @Test
    fun `a lone widget is the first page and everything that can page is offered`() {
        val editor = checkNotNull(StackEditorState.of("weather", all, emptyList()))

        assertEquals(listOf(weather), editor.pages)
        assertEquals(listOf(agenda, notes), editor.others)
        assertFalse(editor.isStack)
        assertTrue(editor.hasRoom)
    }

    @Test
    fun `any member shows the whole stack in its order`() {
        val editor = checkNotNull(StackEditorState.of("weather", all, listOf(stack("notes", "weather"))))

        assertEquals(listOf(notes, weather), editor.pages)
        assertEquals(listOf(agenda), editor.others)
        assertTrue(editor.isStack)
    }

    @Test
    fun `a widget that has gone has no editor`() {
        assertNull(StackEditorState.of("gone", all, emptyList()))
    }
}
