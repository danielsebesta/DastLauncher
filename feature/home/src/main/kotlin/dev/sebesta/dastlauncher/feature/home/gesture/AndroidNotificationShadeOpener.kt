package dev.sebesta.dastlauncher.feature.home.gesture

import android.app.StatusBarManager
import android.content.Context

/**
 * The shade through `StatusBarManager`, guarded by the install-time `EXPAND_STATUS_BAR` permission.
 *
 * The gestures spec (section 6) records that the public `StatusBarManager` reference lists no method that expands a
 * panel: `expandNotificationsPanel()` is hidden, currently usable but subject to change without notice, and a
 * launcher cannot compile against it from the public SDK. The spec chooses this route over an accessibility
 * service (rule 25: the service stays optional and narrow, used only for locking), and asks for the failure message
 * when the call is missing or throws. So the call is made by name, and every failure — the method gone, the
 * platform's non-SDK restrictions refusing it, or a security refusal — comes back as false.
 */
internal class AndroidNotificationShadeOpener(
    context: Context,
    private val call: () -> Boolean = { invokePanelMethod(context.applicationContext, "expandNotificationsPanel") },
    private val quickSettingsCall: () -> Boolean = {
        invokePanelMethod(context.applicationContext, "expandSettingsPanel")
    },
) : NotificationShadeOpener {
    // Every refusal is the spec's failure case, so the result is all the caller needs; nothing is logged.
    override fun open(): Boolean = runCatching(call).getOrDefault(false)

    override fun openQuickSettings(): Boolean = runCatching(quickSettingsCall).getOrDefault(false)

    private companion object {
        fun invokePanelMethod(context: Context, methodName: String): Boolean {
            val manager = context.getSystemService(StatusBarManager::class.java) ?: return false
            manager.javaClass.getMethod(methodName).invoke(manager)
            return true
        }
    }
}
