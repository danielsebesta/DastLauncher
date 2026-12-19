package dev.sebesta.dastlauncher.feature.search.model

import androidx.compose.runtime.Immutable

@Immutable
internal data class FieldTextRequest(val text: String, val selectAll: Boolean = false)
