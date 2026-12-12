package dev.sebesta.dastlauncher.data.icons

import android.graphics.drawable.Drawable
import android.util.Xml
import java.io.StringReader

internal class FakeIconPackPlatform : IconPackPlatform {
    var packs: List<InstalledIconPack> = emptyList()
    val appFilters = mutableMapOf<String, String>()
    val drawableLists = mutableMapOf<String, String>()
    val drawables = mutableMapOf<Pair<String, String>, () -> Drawable?>()
    val forgotten = mutableListOf<String>()
    var appFilterOpens = 0

    override fun installedPacks(): List<InstalledIconPack> = packs

    override fun appFilter(packPackage: String): OpenedXml? {
        appFilterOpens++
        return appFilters[packPackage]?.let { openedXml(it) }
    }

    override fun drawableList(packPackage: String): OpenedXml? = drawableLists[packPackage]?.let { openedXml(it) }

    override fun loadDrawable(packPackage: String, drawableName: String, densityDpi: Int): Drawable? =
        drawables[packPackage to drawableName]?.invoke()

    override fun forget(packPackage: String) {
        forgotten += packPackage
    }

    private fun openedXml(xml: String): OpenedXml {
        val parser = Xml.newPullParser().apply { setInput(StringReader(xml)) }
        return OpenedXml(parser)
    }
}
