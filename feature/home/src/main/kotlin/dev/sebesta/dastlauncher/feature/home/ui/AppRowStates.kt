package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.PrivateEntryBadge
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.feature.home.R

@Immutable
internal data class AppRowStates(
    val profileLabel: String?,
    val tags: List<String>,
    val dimmed: Boolean,
    val suspended: Boolean,
    val showsWorkBadge: Boolean,
    val privateBadge: PrivateEntryBadge? = null,
) {
    val spoken: String? = (listOfNotNull(profileLabel) + tags).takeIf { it.isNotEmpty() }?.joinToString(", ")
}

@Composable
internal fun rememberAppRowStates(app: AppEntry): AppRowStates {
    val paused = stringResource(R.string.home_tag_paused)
    val archived = stringResource(R.string.home_tag_archived)
    val new = stringResource(R.string.home_tag_new)
    val loading = app.loadingPercent?.let { stringResource(R.string.home_tag_loading, it) }
    val profileLabel = when (app.profileKind) {
        ProfileKind.Work -> stringResource(R.string.home_profile_work)
        ProfileKind.Private -> stringResource(R.string.home_profile_private)
        ProfileKind.Personal, ProfileKind.Clone -> null
    }
    return remember(app, paused, archived, new, loading, profileLabel) {
        val tags = listOfNotNull(
            paused.takeIf { app.isProfilePaused || app.isSuspended },
            archived.takeIf { app.isArchived },
            new.takeIf { app.isNew },
            loading,
        )
        AppRowStates(
            profileLabel = profileLabel,
            tags = tags,
            dimmed = app.isProfilePaused || app.isArchived,
            suspended = app.isSuspended,
            showsWorkBadge = app.profileKind == ProfileKind.Work || app.profileKind == ProfileKind.Clone,
            privateBadge = PrivateEntryBadge.takeIf { app.profileKind == ProfileKind.Private },
        )
    }
}
