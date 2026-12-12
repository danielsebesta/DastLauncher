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

/**
 * The device's icon mask: the path the platform clips every adaptive icon to, read from the system resource
 * `config_icon_mask`. It is drawn in a 100 by 100 box. When the device gives none, or gives one that does not parse,
 * a squircle stands in (icon packs spec rule 32 names a rounded square; the squircle is the platform's own default).
 */
internal object SystemIconMask {
    const val PATH_SIZE = 100f

    /** A superellipse built from four cubic curves, in the same 100 by 100 box. */
    const val SQUIRCLE_PATH_DATA =
        "M50,0C85,0 100,15 100,50C100,85 85,100 50,100C15,100 0,85 0,50C0,15 15,0 50,0Z"

    /** The mask's path data, or null when this device does not publish one. */
    // The resource belongs to the framework, so it has no field in this app's R class.
    @SuppressLint("DiscouragedApi")
    fun deviceMaskPathData(resources: Resources = Resources.getSystem()): String? {
        val id = resources.getIdentifier("config_icon_mask", "string", "android")
        return if (id == 0) null else runCatching { resources.getString(id) }.getOrNull()?.takeIf { it.isNotBlank() }
    }

    /** The mask in the 100 by 100 box: [pathData] when it parses, the squircle otherwise. */
    fun path(pathData: String? = deviceMaskPathData()): Path =
        pathData?.let { parse(it) } ?: checkNotNull(parse(SQUIRCLE_PATH_DATA)) { "The squircle path data is valid" }

    private fun parse(pathData: String): Path? = runCatching {
        PathParser().parsePathString(pathData).toPath()
    }.getOrNull()?.takeUnless { it.getBounds().isEmpty }

    fun shape(pathData: String? = deviceMaskPathData()): Shape = MaskShape(path(pathData))
}

/** Scales a mask drawn in a 100 by 100 box to whatever size it is asked to fill. */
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
