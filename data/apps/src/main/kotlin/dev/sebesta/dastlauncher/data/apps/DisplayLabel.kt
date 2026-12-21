package dev.sebesta.dastlauncher.data.apps

import dev.sebesta.dastlauncher.core.model.AppDisplayName

private val lineBreaks = Regex("[\r\n\u0085\u2028\u2029]+")

internal fun displayLabel(systemLabel: String, packageName: String): String {
    val visible = StringBuilder(systemLabel.length)
    lineBreaks.replace(systemLabel, " ").codePoints()
        .filter { Character.getType(it) != Character.FORMAT.toInt() }
        .forEach(visible::appendCodePoint)
    return AppDisplayName.of(visible.trim(), packageName)
}
