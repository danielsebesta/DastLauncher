package dev.sebesta.dastlauncher.core.widgets

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class SavedWidgetRecordTest {
    @Test
    fun persistableDropsPrivateSpace() {
        assertEquals(sample(), sample().persistable())
        assertEquals(sample(WidgetProfileKind.Work), sample(WidgetProfileKind.Work).persistable())
        assertNull(sample(WidgetProfileKind.PrivateSpace).persistable())
    }

    @Test
    fun restoreSkipsWorkWithoutAWorkProfileAndNeverRestoresPrivateSpace() {
        val personal = sample()
        val work = sample(WidgetProfileKind.Work)
        val privateSpace = sample(WidgetProfileKind.PrivateSpace)

        assertEquals(personal, personal.forRestore(workProfileAvailable = false))
        assertEquals(work, work.forRestore(workProfileAvailable = true))
        assertNull(work.forRestore(workProfileAvailable = false))
        assertNull(privateSpace.forRestore(workProfileAvailable = true))
    }

    @Test
    fun rejectsAPlacementThatCannotBeStored() {
        assertThrows(IllegalArgumentException::class.java) {
            WidgetProviderIdentity(packageName = " ", className = WEATHER_CLASS)
        }
        assertThrows(IllegalArgumentException::class.java) {
            sample().copy(heightDp = 0)
        }
        assertThrows(IllegalArgumentException::class.java) {
            sample().copy(savedLabel = " ")
        }
        assertThrows(IllegalArgumentException::class.java) {
            sample().copy(stackId = null)
        }
        assertThrows(IllegalArgumentException::class.java) {
            sample().copy(stackOrder = -1)
        }
        assertThrows(IllegalArgumentException::class.java) {
            sample().copy(hostAppKey = HOST_APP_KEY)
        }
        assertThrows(IllegalArgumentException::class.java) {
            sample(surface = WidgetSurface.AppSheet).copy(stackId = STACK_ID, stackOrder = STACK_ORDER)
        }
    }

    @Test
    fun storesProviderAndSizeButNotADeviceWidgetId() {
        val names = SavedWidgetRecord::class.java.declaredFields.map { it.name }

        assertTrue(names.none { it.contains("appWidget", ignoreCase = true) })
        assertTrue(names.none { it.contains("profileSerial", ignoreCase = true) })
        assertTrue(names.none { it.contains("pending", ignoreCase = true) })
        assertEquals(WEATHER_HEIGHT_DP, sample().heightDp)
        assertEquals(WEATHER_PACKAGE, sample().provider.packageName)
        assertEquals(WEATHER_CLASS, sample().provider.className)
    }
}
