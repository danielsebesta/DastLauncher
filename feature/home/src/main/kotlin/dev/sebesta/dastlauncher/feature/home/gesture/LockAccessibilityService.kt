/*
 * Copyright 2026 ARK-Launcher contributors
 * Modified by DastLauncher contributors, 2026: renamed into DastLauncher's home feature, and the
 * lock-or-report shape (ask the one service, fall back visibly) follows mu-launcher's lock actions.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the License for the
 * specific language governing permissions and limitations under the License.
 */
package dev.sebesta.dastlauncher.feature.home.gesture

import android.accessibilityservice.AccessibilityService
import android.annotation.SuppressLint
import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import android.view.accessibility.AccessibilityEvent

/**
 * Locking the screen is the only thing this service ever does: `performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN)`
 * when a bound gesture asks. It reads no accessibility events and no screen content (the app's
 * `lock_accessibility_service.xml` config declares no event types and no window access), and it is off until
 * the user turns it on in the system accessibility settings. Adapted from ARK-Launcher's lock-only service;
 * home reaches it through [ScreenLocker], the one-interface shape of mu-launcher's lock actions.
 */
@SuppressLint("AccessibilityPolicy")
class LockAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        if (instance === this) instance = null
        super.onDestroy()
    }

    companion object {
        private var instance: LockAccessibilityService? = null

        /** Locks the screen; false when the service is not enabled (or not yet connected). */
        fun lock(): Boolean = instance?.performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN) ?: false

        /** Whether the user has allowed the service in the system accessibility settings. */
        fun isEnabled(context: Context): Boolean {
            val enabled = Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
            ) ?: return false
            val target = ComponentName(context, LockAccessibilityService::class.java)
            return enabled.split(':').any { ComponentName.unflattenFromString(it) == target }
        }
    }
}
