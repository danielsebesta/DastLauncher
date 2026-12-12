package dev.sebesta.dastlauncher.feature.search.model

import androidx.compose.runtime.Immutable

/**
 * Text the field must take from the view model, as when search opens with a hardware key's character or restores the
 * text of the last search (rules 1 and 5). The field applies one request once, so its own typing never fights it.
 *
 * @property selectAll the whole text is selected, so that typing replaces it (rule 5)
 */
@Immutable
internal data class FieldTextRequest(val text: String, val selectAll: Boolean = false)
