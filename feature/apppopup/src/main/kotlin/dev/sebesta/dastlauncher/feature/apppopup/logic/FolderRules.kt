package dev.sebesta.dastlauncher.feature.apppopup.logic

import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.feature.apppopup.AppCandidate
import dev.sebesta.dastlauncher.feature.apppopup.FolderMember

internal fun visibleMembers(members: List<FolderMember>): List<FolderMember> =
    members.filter { it.profile != ProfileKind.Private }

internal fun addableApps(candidates: List<AppCandidate>): List<AppCandidate> =
    candidates.filter { it.profile != ProfileKind.Private }
