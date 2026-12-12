package dev.sebesta.dastlauncher.feature.search.data

internal interface ResultCopier {
    /** Puts [text] on the clipboard. True when the app must say "Copied" itself, because the system does not. */
    fun copy(text: String): Boolean

    /** Puts the localised word for a boolean result on the clipboard. */
    fun copyBoolean(value: Boolean): Boolean = copy(if (value) "true" else "false")
}
