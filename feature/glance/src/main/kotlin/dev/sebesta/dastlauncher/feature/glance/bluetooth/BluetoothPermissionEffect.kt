package dev.sebesta.dastlauncher.feature.glance.bluetooth

import android.Manifest
import android.app.Activity
import android.os.Build
import android.os.SystemClock
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import dev.sebesta.dastlauncher.feature.glance.GlanceEvent

@Composable
internal fun BluetoothPermissionEffect(toAsk: Boolean, onEvent: (GlanceEvent) -> Unit) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) ConnectPermissionEffect(toAsk, onEvent)
}

@RequiresApi(Build.VERSION_CODES.S)
@Composable
private fun ConnectPermissionEffect(toAsk: Boolean, onEvent: (GlanceEvent) -> Unit) {
    val activity = LocalActivity.current
    val question = remember { PermissionQuestion() }
    val request = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        val explainable = activity.explainsBluetooth()
        val dialogShown = question.dialogShown(explainable, SystemClock.elapsedRealtime())
        val canAskAgain = dialogShown && question.canAskAgain(explainable)
        onEvent(GlanceEvent.BluetoothPermissionAnswered(granted, canAskAgain, dialogShown))
    }
    LaunchedEffect(toAsk) {
        if (!toAsk) return@LaunchedEffect
        question.asked(explainableBefore = activity.explainsBluetooth(), nowMillis = SystemClock.elapsedRealtime())
        request.launch(Manifest.permission.BLUETOOTH_CONNECT)
    }
}

@RequiresApi(Build.VERSION_CODES.S)
private fun Activity?.explainsBluetooth(): Boolean =
    this?.shouldShowRequestPermissionRationale(Manifest.permission.BLUETOOTH_CONNECT) == true

internal class PermissionQuestion {
    private var explainableBefore = false
    private var askedAtMillis = 0L

    fun asked(explainableBefore: Boolean, nowMillis: Long) {
        this.explainableBefore = explainableBefore
        askedAtMillis = nowMillis
    }

    fun dialogShown(explainableNow: Boolean, nowMillis: Long): Boolean =
        explainableNow || explainableBefore || nowMillis - askedAtMillis >= DIALOG_MIN_MILLIS

    fun canAskAgain(explainableNow: Boolean): Boolean = explainableNow || !explainableBefore

    private companion object {
        const val DIALOG_MIN_MILLIS = 400L
    }
}
