package dev.sebesta.dastlauncher.feature.widgets.data

import dev.sebesta.dastlauncher.data.widgets.WidgetProfileKind
import org.junit.Assert.assertEquals
import org.junit.Test

class WidgetPlacementEntityTest {
    @Test
    fun `stored private or unknown profile kind fails closed`() {
        assertEquals(WidgetProfileKind.PrivateSpace, entity(profileKind = "private").toPlacement().profileKind)
        assertEquals(WidgetProfileKind.PrivateSpace, entity(profileKind = "future-kind").toPlacement().profileKind)
        assertEquals(WidgetProfileKind.PrivateSpace, entity(profileKind = "").toPlacement().profileKind)
    }

    @Test
    fun `stored personal and work kinds round trip`() {
        assertEquals(WidgetProfileKind.Personal, entity(profileKind = "personal").toPlacement().profileKind)
        assertEquals(WidgetProfileKind.Work, entity(profileKind = "work").toPlacement().profileKind)
    }

    private fun entity(profileKind: String) = WidgetPlacementEntity(
        uuid = "uuid",
        appWidgetId = 7,
        providerPackage = "com.example",
        providerClass = "com.example.Widget",
        profileKind = profileKind,
        profileSerial = null,
        surface = "home_inline",
        heightDp = 100,
        savedLabel = "Example",
        isPendingConfig = false,
    )
}
