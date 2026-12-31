package dev.sebesta.dastlauncher.core.ui

import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import java.util.Date

@Composable
fun rememberClockTime(millis: Long): String {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    return remember(millis, context, configuration) { DateFormat.getTimeFormat(context).format(Date(millis)) }
}
