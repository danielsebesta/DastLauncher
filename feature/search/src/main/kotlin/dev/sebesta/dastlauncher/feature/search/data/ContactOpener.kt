package dev.sebesta.dastlauncher.feature.search.data

internal interface ContactOpener {
    /** Opens the contact behind a result row in the contacts app; false when no app can (section 3). */
    fun open(lookupUri: String): Boolean
}
