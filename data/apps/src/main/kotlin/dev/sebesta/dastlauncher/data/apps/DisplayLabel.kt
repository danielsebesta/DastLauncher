package dev.sebesta.dastlauncher.data.apps

private val lineBreaks = Regex("[\r\n\u0085\u2028\u2029]+")

/**
 * The label every surface shows: line breaks become spaces, and invisible formatting characters (bidirectional marks,
 * zero-width characters) are dropped, because they make identical names sort and match differently.
 */
internal fun displayLabel(systemLabel: String, packageName: String): String {
    val visible = StringBuilder(systemLabel.length)
    lineBreaks.replace(systemLabel, " ").codePoints()
        .filter { Character.getType(it) != Character.FORMAT.toInt() }
        .forEach(visible::appendCodePoint)
    return visible.trim().toString().ifEmpty { packageName }
}
