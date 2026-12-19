package dev.sebesta.dastlauncher.feature.home

import android.content.Context
import android.view.accessibility.AccessibilityManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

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
