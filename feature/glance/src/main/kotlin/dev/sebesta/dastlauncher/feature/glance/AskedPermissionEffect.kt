package dev.sebesta.dastlauncher.feature.glance

import android.app.Activity
import android.os.SystemClock
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

@Composable
internal fun AskedPermissionEffect(
    permission: String,
    toAsk: Boolean,
    onAnswer: (granted: Boolean, canAskAgain: Boolean, dialogShown: Boolean) -> Unit,
) {
    val activity = LocalActivity.current
    val question = remember { PermissionQuestion() }
    var asked by rememberSaveable { mutableStateOf(false) }
    val request = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        val explainable = activity.explains(permission)
        val dialogShown = question.dialogShown(explainable, SystemClock.elapsedRealtime())
        onAnswer(granted, dialogShown && question.canAskAgain(explainable), dialogShown)
    }
    LaunchedEffect(toAsk) {
        if (!toAsk || asked) {
            asked = toAsk
            return@LaunchedEffect
        }
        asked = true
        question.asked(explainableBefore = activity.explains(permission), nowMillis = SystemClock.elapsedRealtime())
        request.launch(permission)
    }
}

private fun Activity?.explains(permission: String): Boolean =
    this?.shouldShowRequestPermissionRationale(permission) == true
