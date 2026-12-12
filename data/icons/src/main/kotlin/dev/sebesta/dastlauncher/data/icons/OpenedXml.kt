package dev.sebesta.dastlauncher.data.icons

import org.xmlpull.v1.XmlPullParser

/** One xml file of a pack, wherever the pack keeps it. Closing it closes what it was opened from. */
internal class OpenedXml(val parser: XmlPullParser, private val onClose: () -> Unit = {}) : AutoCloseable {
    override fun close() = onClose()
}
