package dev.sebesta.dastlauncher.feature.home

import android.content.Context
import android.view.accessibility.AccessibilityManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/**
 * Reads [AccessibilityManager] at offer time. A missing manager answers as if a service were on:
 * the extended window is the safe side to err on, because a snackbar that outlives a too-short
 * undo window commits under a user who is still exploring to Undo.
 */
internal class AndroidUndoAccessibility @Inject constructor(
    @ApplicationContext private val context: Context,
) : UndoAccessibility {
    override fun plan(): UndoSnackbarPlan {
        val manager = context.getSystemService(AccessibilityManager::class.java)
        return UndoSnackbarPolicy.plan(
            accessibilityEnabled = manager?.isEnabled ?: true,
            touchExplorationEnabled = manager?.isTouchExplorationEnabled ?: true,
        )
    }
}
