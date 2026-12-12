package dev.sebesta.dastlauncher.feature.search.data

internal interface ResultCopier {
    /** Puts [text] on the clipboard. True when the app must say "Copied" itself, because the system does not. */
    fun copy(text: String): Boolean
}
