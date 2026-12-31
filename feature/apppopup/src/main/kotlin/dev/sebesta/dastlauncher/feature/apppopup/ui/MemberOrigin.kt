package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import dev.sebesta.dastlauncher.feature.apppopup.FolderMember
import dev.sebesta.dastlauncher.feature.apppopup.R

@Composable
internal fun FolderMember.originText(): String? =
    ownerName?.let { stringResource(R.string.apppopup_shortcut_of, it) }

internal fun Modifier.speaksOrigin(origin: String?): Modifier =
    if (origin == null) this else semantics { stateDescription = origin }
