package dev.sebesta.dastlauncher.data.icons

import android.graphics.drawable.Drawable
import org.xmlpull.v1.XmlPullParser

/**
 * The parts of the system the icon pack reader uses, behind an interface so the reading can be tested with a fake.
 * Calls block and read another app's resources; the pack source runs them off the main thread.
 */
internal interface IconPackPlatform {
    /** Every installed pack, in no particular order, with its version stamp and whether it declares itself themed. */
    fun installedPacks(): List<InstalledIconPack>

    /**
     * The pack's mapping, opened at the first place the pack keeps it: xml resources, raw resources or assets. Null
     * when the pack has no mapping. Close the result after reading.
     */
    fun appFilter(packPackage: String): OpenedXml?

    /** The pack's drawable list, or null when it has none. Close the result after reading. */
    fun drawableList(packPackage: String): OpenedXml?

    /** The pack's named drawable at [densityDpi], or null when the pack or the drawable is gone. */
    fun loadDrawable(packPackage: String, drawableName: String, densityDpi: Int): Drawable?

    /** Drops what the platform kept for the pack, after it was updated, changed or removed. */
    fun forget(packPackage: String)

    /** Drops every cached pack resource set, after the host configuration changes. */
    fun forgetAll() = Unit
}
