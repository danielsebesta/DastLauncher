package dev.sebesta.dastlauncher.feature.glance.steps

import android.os.Build
import androidx.compose.runtime.Composable
import dev.sebesta.dastlauncher.feature.glance.AskedPermissionEffect
import dev.sebesta.dastlauncher.feature.glance.GlanceEvent

@Composable
fun StepsPermissionEffect(toAsk: Boolean, onEvent: (GlanceEvent) -> Unit) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) return
    AskedPermissionEffect(StepsSource.PERMISSION, toAsk) { granted, _, dialogShown ->
        onEvent(GlanceEvent.StepsPermissionAnswered(granted, dialogShown))
    }
}
