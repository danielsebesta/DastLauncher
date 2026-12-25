package dev.sebesta.dastlauncher.core.designsystem.shape

import android.content.res.Configuration
import androidx.compose.ui.graphics.Shape

internal class SystemIconShapeCache(private val create: () -> Shape = { SystemIconMask.shape() }) {
    private var configuration: Configuration? = null
    private var shape: Shape? = null

    @Synchronized
    fun shapeFor(current: Configuration): Shape {
        val cached = shape
        if (cached != null && current == configuration) return cached
        return create().also {
            shape = it
            configuration = Configuration(current)
        }
    }

    companion object {
        val Shared = SystemIconShapeCache()
    }
}
