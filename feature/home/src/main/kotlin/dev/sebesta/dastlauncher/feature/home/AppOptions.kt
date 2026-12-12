package dev.sebesta.dastlauncher.feature.home

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.feature.apppopup.AppSheetContent

/**
 * What the app sheet is open for: the entry, everything the sheet draws for it, and the note it shows after an action.
 */
@Immutable
data class AppOptions(
    val app: AppEntry,
    val content: AppSheetContent,
    val notice: OptionsNotice? = null,
) {
    /** Never the names: the sheet may be open for a Private Space app (app index spec rule 65). */
    override fun toString(): String = "AppOptions(profileKind=${app.profileKind}, notice=$notice)"
}
