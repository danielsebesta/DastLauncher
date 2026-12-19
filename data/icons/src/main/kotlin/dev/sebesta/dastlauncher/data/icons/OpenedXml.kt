package dev.sebesta.dastlauncher.data.icons

import org.xmlpull.v1.XmlPullParser

internal class OpenedXml(val parser: XmlPullParser, private val onClose: () -> Unit = {}) : AutoCloseable {
    override fun close() = onClose()
}
