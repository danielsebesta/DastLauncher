package dev.sebesta.dastlauncher.feature.search

import dev.sebesta.dastlauncher.data.search.Availability
import dev.sebesta.dastlauncher.data.search.EntryResult
import dev.sebesta.dastlauncher.data.search.HiddenLevel

internal object AutoLaunch {
    private const val MIN_LENGTH = 2

    fun appToLaunch(
        previousText: String,
        text: String,
        apps: List<EntryResult>,
        composing: Boolean,
    ): EntryResult? {
        if (composing || text.length < MIN_LENGTH) return null
        if (text.length <= previousText.length || !text.startsWith(previousText)) return null
        val only = apps.singleOrNull() ?: return null
        if (!only.isStrong) return null
        if (only.entry.hidden != HiddenLevel.Everywhere) return null
        if (only.entry.availability != Availability.Available) return null
        return only
    }
}
