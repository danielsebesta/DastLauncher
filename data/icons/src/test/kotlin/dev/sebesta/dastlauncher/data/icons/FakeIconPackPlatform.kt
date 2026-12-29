package dev.sebesta.dastlauncher.data.icons

import android.graphics.drawable.Drawable
import android.util.Xml
import java.io.StringReader

internal class FakeIconPackPlatform : IconPackPlatform {
    var packs: List<InstalledIconPack> = emptyList()
    var installedPacksFailure: Throwable? = null
    val appFilters = mutableMapOf<String, String>()
    val appFilterFailures = mutableMapOf<String, Throwable>()
    val drawableLists = mutableMapOf<String, String>()
    val drawables = mutableMapOf<Pair<String, String>, () -> Drawable?>()
    val drawableFailures = mutableMapOf<Pair<String, String>, Throwable>()
    val forgotten = mutableListOf<String>()
    var appFilterOpens = 0
    var lookUps = 0

    override fun installedPacks(): List<InstalledIconPack> {
        lookUps++
        installedPacksFailure?.let { throw it }
        return packs
    }

    override fun appFilter(packPackage: String): OpenedXml? {
        appFilterOpens++
        appFilterFailures[packPackage]?.let { throw it }
        return appFilters[packPackage]?.let { openedXml(it) }
    }

    override fun drawableList(packPackage: String): OpenedXml? = drawableLists[packPackage]?.let { openedXml(it) }

    override fun loadDrawable(packPackage: String, drawableName: String, densityDpi: Int): Drawable? {
        drawableFailures[packPackage to drawableName]?.let { throw it }
        return drawables[packPackage to drawableName]?.invoke()
    }

    override fun hasDrawable(packPackage: String, drawableName: String): Boolean =
        (packPackage to drawableName) in drawables

    override fun forget(packPackage: String) {
        forgotten += packPackage
    }

    private fun openedXml(xml: String): OpenedXml {
        val parser = Xml.newPullParser().apply { setInput(StringReader(xml)) }
        return OpenedXml(parser)
    }
}
