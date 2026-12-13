/*
 * Copyright 2026 ARK-Launcher contributors
 * Modified by DastLauncher contributors, 2026:
 * took the appfilter parse loop from core/data/.../IconPack.kt (AppFilterLoader.parse), kept the component as the raw
 * `ComponentInfo{…}` string for core/iconresolve to match with, added the calendar elements, dropped duplicate
 * components in favour of the resolver's first-match, strips file extensions from drawable names, and reads the
 * iconback, iconmask, iconupon and scale elements some packs write beside their items.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package dev.sebesta.dastlauncher.data.icons

import dev.sebesta.dastlauncher.data.icons.resolve.IconPackCatalog
import org.xmlpull.v1.XmlPullParser

/** Reads an `appfilter` into items, calendar series and the pack's fallback layers. Malformed entries are dropped. */
internal object AppFilterParser {
    fun parse(parser: XmlPullParser): ParsedAppFilter {
        val items = mutableListOf<IconPackCatalog.Item>()
        val calendars = mutableListOf<IconPackCatalog.Calendar>()
        var back: List<String> = emptyList()
        var mask: String? = null
        var upon: String? = null
        var scale: Float? = null
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG) {
                when (parser.name) {
                    "item" -> item(parser)?.let(items::add)
                    "calendar" -> calendar(parser)?.let(calendars::add)
                    "iconback" -> back = imageNames(parser)
                    "iconmask" -> mask = imageNames(parser).firstOrNull()
                    "iconupon" -> upon = imageNames(parser).firstOrNull()
                    "scale" -> scale = parser.getAttributeValue(null, "factor")?.toFloatOrNull()?.takeIf { it > 0 }
                }
            }
            event = parser.next()
        }
        val composition = PackComposition(back, mask, upon, scale).takeIf { it.isDefined }
        return ParsedAppFilter(items, calendars, composition)
    }

    private fun imageNames(parser: XmlPullParser): List<String> =
        (0 until parser.attributeCount)
            .filter { index -> parser.getAttributeName(index).startsWith("img") }
            .mapNotNull { index -> packDrawableName(parser.getAttributeValue(index)) }

    private fun item(parser: XmlPullParser): IconPackCatalog.Item? {
        val component = componentName(parser.getAttributeValue(null, "component"))
        val drawable = packDrawableName(parser.getAttributeValue(null, "drawable"))
        return if (component == null || drawable == null) null else IconPackCatalog.Item(component, drawable)
    }

    private fun calendar(parser: XmlPullParser): IconPackCatalog.Calendar? {
        val component = componentName(parser.getAttributeValue(null, "component"))
        val prefix = parser.getAttributeValue(null, "prefix")?.trim().orEmpty()
        return if (component == null || prefix.isEmpty()) null else IconPackCatalog.Calendar(component, prefix)
    }

    /** The raw component string: exact component, generic `:KEY`, or `ComponentInfo{…}:KEY`. */
    private fun componentName(raw: String?): String? {
        val trimmed = raw?.trim().orEmpty()
        if (trimmed.isEmpty()) return null
        return trimmed.takeIf { componentInfo.matches(it) || genericKey.matches(it) || suffixedKey.matches(it) }
    }

    private val componentInfo = Regex("""ComponentInfo\{[^/{}]+/[^{}]+}""")
    private val genericKey = Regex("""^:[A-Z][A-Z0-9_]*$""")
    private val suffixedKey = Regex("""ComponentInfo\{[^/{}]+/[^{}]+\}(:[A-Z][A-Z0-9_]*)$""")
}

/** One pack's mapping as the file wrote it. */
internal data class ParsedAppFilter(
    val items: List<IconPackCatalog.Item>,
    val calendars: List<IconPackCatalog.Calendar>,
    val composition: PackComposition? = null,
)

/** The drawable's resource name, without a file extension the pack may have left on it. */
internal fun packDrawableName(raw: String?): String? =
    raw?.trim()?.substringBeforeLast('.')?.takeIf { it.isNotEmpty() }
