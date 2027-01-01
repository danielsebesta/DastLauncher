package dev.sebesta.dastlauncher.feature.home.gesture

import android.app.StatusBarManager
import android.content.Context

internal class AndroidNotificationShadeOpener(
    context: Context,
    private val call: () -> Boolean = { invokePanelMethod(context.applicationContext, "expandNotificationsPanel") },
    private val quickSettingsCall: () -> Boolean = {
        invokePanelMethod(context.applicationContext, "expandSettingsPanel")
    },
) {
    fun open(): Boolean = runCatching(call).getOrDefault(false)

    fun openQuickSettings(): Boolean = runCatching(quickSettingsCall).getOrDefault(false)

    private companion object {
        fun invokePanelMethod(context: Context, methodName: String): Boolean {
            val manager = context.getSystemService(StatusBarManager::class.java) ?: return false
            manager.javaClass.getMethod(methodName).invoke(manager)
            return true
        }
    }
}
