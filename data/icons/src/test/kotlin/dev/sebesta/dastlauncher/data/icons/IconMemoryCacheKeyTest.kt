package dev.sebesta.dastlauncher.data.icons

import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.model.AppEntryId
import org.junit.Assert.assertNotEquals
import org.junit.Test

class IconMemoryCacheKeyTest {
    @Test
    fun `shape changes cannot reuse a differently rendered bitmap`() {
        val id = AppEntryId("com.example", "com.example.Main", profileSerial = 0)
        val system = IconRequest(id, IconMask.None, IconStyle.Colour, 120, appIconShape = AppIconShape.System)
        val circle = system.copy(appIconShape = AppIconShape.Circle)

        assertNotEquals(system.cacheKey(), circle.cacheKey())
    }
}
