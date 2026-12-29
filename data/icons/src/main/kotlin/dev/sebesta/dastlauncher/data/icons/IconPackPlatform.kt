package dev.sebesta.dastlauncher.data.icons

import android.graphics.drawable.Drawable
import org.xmlpull.v1.XmlPullParser

internal interface IconPackPlatform {
    fun installedPacks(): List<InstalledIconPack>

    fun appFilter(packPackage: String): OpenedXml?

    fun drawableList(packPackage: String): OpenedXml?

    fun loadDrawable(packPackage: String, drawableName: String, densityDpi: Int): Drawable?

    fun hasDrawable(packPackage: String, drawableName: String): Boolean

    fun forget(packPackage: String)

    fun forgetAll() = Unit
}
