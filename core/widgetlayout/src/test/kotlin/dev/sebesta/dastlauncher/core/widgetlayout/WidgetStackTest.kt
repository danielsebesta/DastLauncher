package dev.sebesta.dastlauncher.core.widgetlayout

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetStackTest {
    @Test
    fun holdsAtMostFourWidgetsAndRefusesAFifthUnchanged() {
        val full = WidgetStack(listOf(PAGE_A, PAGE_B, PAGE_C, PAGE_D))
        val refused = full.withAdded(PAGE_E)

        assertEquals(WidgetStackLimits.MAX_WIDGETS, full.size)
        assertTrue(full.isFull)
        assertNull(refused)
        assertEquals(listOf(PAGE_A, PAGE_B, PAGE_C, PAGE_D), full.memberKeys)
    }

    @Test
    fun addsUntilTheFourthPage() {
        val two = WidgetStack(listOf(PAGE_A, PAGE_B))
        val three = checkNotNull(two.withAdded(PAGE_C))
        val four = checkNotNull(three.withAdded(PAGE_D))

        assertEquals(listOf(PAGE_A, PAGE_B, PAGE_C), three.memberKeys)
        assertEquals(listOf(PAGE_A, PAGE_B, PAGE_C, PAGE_D), four.memberKeys)
        assertFalse(three.isFull)
        assertTrue(four.isFull)
    }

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
            WidgetStack(listOf(PAGE_A, PAGE_B, PAGE_C, PAGE_D, PAGE_E))
        }
        assertThrows(IllegalArgumentException::class.java) {
            WidgetStack(listOf(PAGE_A, PAGE_A))
        }
        assertThrows(IllegalArgumentException::class.java) {
            WidgetStack(listOf(" "))
        }
    }
}

private const val PAGE_A = "a"
private const val PAGE_B = "b"
private const val PAGE_C = "c"
private const val PAGE_D = "d"
private const val PAGE_E = "e"
