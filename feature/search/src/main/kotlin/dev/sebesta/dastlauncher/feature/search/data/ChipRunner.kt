package dev.sebesta.dastlauncher.feature.search.data

import dev.sebesta.dastlauncher.feature.search.model.ActionChip

internal interface ChipRunner {
    /** Hands the chip's action to the app that handles it. False when no app can. */
    fun run(chip: ActionChip): Boolean
}
