package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.modes.ModesRootSummary

/**
 * The settings-root Modes row summary as a string resource plus its one argument, kept pure so the
 * mapping is unit-testable without Compose: pinned beats active beats automatic is
 * [dev.sebesta.dastlauncher.feature.settings.modes.ModesNavigation.rootSummary]'s decision, this only
 * names the words. The mode name is the user's own, shown on their root row and nowhere else.
 */
@StringRes
internal fun ModesRootSummary.summaryRes(): Int = when (this) {
    ModesRootSummary.Automatic -> R.string.settings_modes_summary_none
    is ModesRootSummary.Pinned -> R.string.settings_modes_summary_pinned
    is ModesRootSummary.Active -> R.string.settings_modes_summary_active
}

/** The mode name the summary names, or null for automatic, whose string takes no argument. */
internal fun ModesRootSummary.summaryName(): String? = when (this) {
    ModesRootSummary.Automatic -> null
    is ModesRootSummary.Pinned -> modeName
    is ModesRootSummary.Active -> modeName
}

@Composable
internal fun ModesRootSummary.summaryText(): String {
    val name = summaryName()
    return if (name == null) stringResource(summaryRes()) else stringResource(summaryRes(), name)
}
