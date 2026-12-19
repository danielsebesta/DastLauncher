package dev.sebesta.dastlauncher.feature.search.data

import dev.sebesta.dastlauncher.feature.search.model.StoreApp

internal interface StoreSearch {
    fun find(): StoreApp?

    fun open(query: String): Boolean
}
