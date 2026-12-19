package dev.sebesta.dastlauncher.feature.search.data

internal interface ContactOpener {
    fun open(lookupUri: String): Boolean
}
