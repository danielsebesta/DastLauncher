package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bluetooth
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.ui.graphics.vector.ImageVector
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.AccessKind

internal class AccessLook(val icon: ImageVector, @param:StringRes val title: Int, @param:StringRes val text: Int)

internal val AccessKind.look: AccessLook
    get() = when (this) {
        AccessKind.Notifications ->
            AccessLook(
                Icons.Outlined.Notifications,
                R.string.wizard_access_notifications,
                R.string.wizard_access_notifications_text,
            )

        AccessKind.Usage -> AccessLook(
            Icons.Outlined.Insights,
            R.string.wizard_access_usage,
            R.string.wizard_access_usage_text,
        )

        AccessKind.Calendar ->
            AccessLook(
                Icons.Outlined.CalendarToday,
                R.string.wizard_access_calendar,
                R.string.wizard_access_calendar_text,
            )

        AccessKind.Bluetooth ->
            AccessLook(
                Icons.Outlined.Bluetooth,
                R.string.wizard_access_bluetooth,
                R.string.wizard_access_bluetooth_text,
            )
    }
