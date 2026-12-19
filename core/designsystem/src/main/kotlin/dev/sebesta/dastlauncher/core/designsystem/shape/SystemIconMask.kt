package dev.sebesta.dastlauncher.core.designsystem.shape

import android.annotation.SuppressLint
import android.content.res.Resources
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection

internal object SystemIconMask {
    const val PATH_SIZE = 100f

    const val SQUIRCLE_PATH_DATA =
        "M50,0C85,0 100,15 100,50C100,85 85,100 50,100C15,100 0,85 0,50C0,15 15,0 50,0Z"

    @SuppressLint("DiscouragedApi")
    fun deviceMaskPathData(resources: Resources = Resources.getSystem()): String? {
        val id = resources.getIdentifier("config_icon_mask", "string", "android")
        return if (id == 0) null else runCatching { resources.getString(id) }.getOrNull()?.takeIf { it.isNotBlank() }
    }

    fun path(pathData: String? = deviceMaskPathData()): Path =
        pathData?.let { parse(it) } ?: checkNotNull(parse(SQUIRCLE_PATH_DATA)) { "The squircle path data is valid" }

    private fun parse(pathData: String): Path? = runCatching {
        PathParser().parsePathString(pathData).toPath()
    }.getOrNull()?.takeUnless { it.getBounds().isEmpty }

    fun shape(pathData: String? = deviceMaskPathData()): Shape = MaskShape(path(pathData))
}

private class MaskShape(private val mask: Path) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val scaled = Path().apply {
            addPath(mask)
            transform(
                Matrix().apply {
                    scale(size.width / SystemIconMask.PATH_SIZE, size.height / SystemIconMask.PATH_SIZE)
                },
            )
        }
        return Outline.Generic(scaled)
    }
}
