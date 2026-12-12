package dev.sebesta.dastlauncher.feature.home

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.model.AppEntry

/**
 * What the app sheet is open for.
 *
 * @property canFavourite false for private apps: nothing about them is stored (app index spec rule 56).
 */
@Immutable
data class AppOptions(
    val app: AppEntry,
    val isFavourite: Boolean,
    val canFavourite: Boolean,
)
