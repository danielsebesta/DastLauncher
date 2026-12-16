package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.PrivateEntryBadge
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.feature.home.R

/**
 * How a row shows what state its app is in (app index spec, "What an entry is"). State is never shown by colour or
 * dimming alone: every state has a text tag, and TalkBack reads the profile and the tags after the name.
 *
 * @property profileLabel spoken after the name for work and private apps ("Gmail, work, paused").
 * @property tags the short text tags drawn under the name, in the order they are spoken.
 * @property dimmed the app cannot be opened right now, but a tap still asks the system; only the icon is dimmed, so
 *   the label and tags keep full contrast.
 * @property suspended the system has paused the app: the icon is greyscale and faint and the label takes the
 *   secondary colour, but the row is not dimmed as a whole and a tap still launches it (the system explains).
 * @property showsWorkBadge the icon carries the work badge.
 * @property privateBadge the lock badge on a private entry, or null. Its text form is a type name and a count.
 */
@Immutable
internal data class AppRowStates(
    val profileLabel: String?,
    val tags: List<String>,
    val dimmed: Boolean,
    val suspended: Boolean,
    val showsWorkBadge: Boolean,
    val privateBadge: PrivateEntryBadge? = null,
) {
    /** The states in speaking order, or null when the row is a plain personal app. */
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
