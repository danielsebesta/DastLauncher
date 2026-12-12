/*
 * Copyright 2026 ARK-Launcher contributors
 * Modified by DastLauncher contributors, 2026:
 * took the drawable-list parse from core/data/.../IconPack.kt (parseDrawableList); the category grouping is not kept
 * and file extensions are stripped from the names.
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

import org.xmlpull.v1.XmlPullParser

/**
 * Reads the pack's `drawable` list: every drawable it offers, in the pack's own order, once each. The category
 * grouping is not kept; version 1.0 shows no groups.
 */
internal object DrawableListParser {
    fun parse(parser: XmlPullParser): List<String> {
        val names = LinkedHashSet<String>()
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG && parser.name == "item") {
                packDrawableName(parser.getAttributeValue(null, "drawable"))?.let(names::add)
            }
            event = parser.next()
        }
        return names.toList()
    }
}
