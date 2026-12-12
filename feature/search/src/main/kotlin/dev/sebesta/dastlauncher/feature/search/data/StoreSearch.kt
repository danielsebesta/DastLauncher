package dev.sebesta.dastlauncher.feature.search.data

import dev.sebesta.dastlauncher.feature.search.model.StoreApp

internal interface StoreSearch {
    /** The app store that can search for apps, or null when none is installed. */
    fun find(): StoreApp?

    /** Hands [query] to the app store. False when no app can take it. */
    fun open(query: String): Boolean
}
