package dev.sebesta.dastlauncher.data.search

import dev.sebesta.dastlauncher.data.search.match.FieldRole

/** Another text an item can be found by, besides its title. */
data class SearchField(val text: String, val role: FieldRole)
