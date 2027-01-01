package dev.sebesta.dastlauncher.data.widgets

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class WidgetStackTest {
    @Test
    fun removingTheLastPageClearsTheStack() {
        val one = WidgetStack(listOf(PAGE_A))
        assertNull(one.without(PAGE_A))
        assertEquals(listOf(PAGE_A), checkNotNull(WidgetStack(listOf(PAGE_A, PAGE_B)).without(PAGE_B)).memberKeys)
    }

    @Test
    fun rejectsAnEmptyOrOversizedConstruction() {
        assertThrows(IllegalArgumentException::class.java) {
            WidgetStack(emptyList())
        }
        assertThrows(IllegalArgumentException::class.java) {
            WidgetStack(pages(WidgetStackLimits.MAX_WIDGETS + 1))
        }
        assertThrows(IllegalArgumentException::class.java) {
            WidgetStack(listOf(PAGE_A, PAGE_A))
        }
        assertThrows(IllegalArgumentException::class.java) {
            WidgetStack(listOf(" "))
        }
    }

    private fun pages(count: Int) = List(count) { "page $it" }
}

private const val PAGE_A = "a"
private const val PAGE_B = "b"
