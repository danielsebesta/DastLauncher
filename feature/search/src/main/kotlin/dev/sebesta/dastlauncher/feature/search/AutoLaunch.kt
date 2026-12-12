package dev.sebesta.dastlauncher.feature.search

import dev.sebesta.dastlauncher.data.search.Availability
import dev.sebesta.dastlauncher.data.search.EntryResult
import dev.sebesta.dastlauncher.data.search.HiddenLevel

/**
 * Rule 40: the one app that opens without Enter. Auto-launch is a setting, and even when it is on it needs a text the
 * user has just made longer, of two or more characters, that matches exactly one app strongly, and that app has to be
 * available and shown everywhere.
 */
internal object AutoLaunch {
    private const val MIN_LENGTH = 2

    /**
     * @param previousText the text before the last edit, which the new text has to extend
     * @param composing whether the keyboard is still composing, which stops auto-launch until it commits
     */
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
