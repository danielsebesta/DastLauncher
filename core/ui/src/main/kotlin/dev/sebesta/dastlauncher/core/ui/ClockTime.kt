package dev.sebesta.dastlauncher.core.ui

import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import java.util.Date

@Composable
fun rememberClockTime(millis: Long): String {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    var returns by remember { mutableIntStateOf(0) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { returns++ }
    return remember(millis, context, configuration, returns) { DateFormat.getTimeFormat(context).format(Date(millis)) }
}
