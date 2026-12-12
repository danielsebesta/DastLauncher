package dev.sebesta.dastlauncher.feature.search.model

import androidx.compose.runtime.Immutable

/** The app store that a store search opens. [name] is null when several stores can handle it and the user picks. */
@Immutable
internal data class StoreApp(val name: String?)
