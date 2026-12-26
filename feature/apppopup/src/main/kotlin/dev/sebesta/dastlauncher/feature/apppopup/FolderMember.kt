package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.ProfileKind

@Immutable
data class FolderMember(
    val id: String,
    val name: String,
    val kind: Kind,
    val profile: ProfileKind,
    val profileLabel: String? = null,
    val paused: Boolean = false,
    val suspended: Boolean = false,
    val archived: Boolean = false,
    val hidden: Boolean = false,
    val preview: String? = null,
    val customIconEntryId: AppEntryId? = null,
) {
    enum class Kind { App, Shortcut }
}
