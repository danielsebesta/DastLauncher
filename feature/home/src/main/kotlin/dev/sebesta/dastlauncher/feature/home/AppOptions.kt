package dev.sebesta.dastlauncher.feature.home

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.feature.apppopup.AppSheetContent

@Immutable
data class AppOptions(
    val app: AppEntry,
    val content: AppSheetContent,
    val notice: OptionsNotice? = null,
) {
    override fun toString(): String = "AppOptions(profileKind=${app.profileKind}, notice=$notice)"
}
