package dev.sebesta.dastlauncher.feature.apppopup.ui

import dev.sebesta.dastlauncher.feature.apppopup.RowNotification
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationPresenceTest {
    private val presence = NotificationPresence()

    @Test
    fun theFirstCardsAreThereAtOnceAndLaterOnesEnter() {
        val first = presence.update(listOf(card("a")))
        val second = presence.update(listOf(card("b"), card("a")))

        assertTrue(first.single().visibility.currentState)
        assertFalse(second.first().visibility.currentState)
        assertTrue(second.first().visibility.targetState)
    }

    @Test
    fun aCardThatLeavesKeepsItsPlaceUntilItIsForgotten() {
        presence.update(listOf(card("a"), card("b"), card("c")))

        val leaving = presence.update(listOf(card("a"), card("c")))
        assertEquals(listOf("a", "b", "c"), leaving.map { it.notification.key })
        assertFalse(leaving[1].visibility.targetState)

        presence.forget("b")
        assertEquals(listOf("a", "c"), presence.update(listOf(card("a"), card("c"))).map { it.notification.key })
        assertEquals(1, presence.departures)
    }

    @Test
    fun aCardThatComesBackWhileLeavingStays() {
        presence.update(listOf(card("a"), card("b")))
        presence.update(listOf(card("b")))

        val back = presence.update(listOf(card("a"), card("b")))
        presence.forget("a")

        assertTrue(back.first().visibility.targetState)
        assertEquals(2, presence.update(listOf(card("a"), card("b"))).size)
    }

    private fun card(key: String) = RowNotification(key, title = key, body = "", postedAtMillis = 0)
}
