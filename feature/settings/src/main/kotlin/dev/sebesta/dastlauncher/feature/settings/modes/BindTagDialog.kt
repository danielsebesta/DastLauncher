package dev.sebesta.dastlauncher.feature.settings.modes

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Nfc
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import dev.sebesta.dastlauncher.core.designsystem.illustration.Illustration
import dev.sebesta.dastlauncher.core.designsystem.illustration.IllustrationImage
import dev.sebesta.dastlauncher.core.designsystem.illustration.hasRoomForIllustration
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.ui.nfc.TagReader
import dev.sebesta.dastlauncher.core.ui.nfc.rememberNfcSwitchedOn
import dev.sebesta.dastlauncher.feature.settings.R
import kotlinx.coroutines.launch

@Composable
internal fun BindTagDialog(onBind: (String) -> Unit, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val switchedOn by rememberNfcSwitchedOn()
    var changingTag by rememberSaveable { mutableStateOf(false) }
    ReadTags(switchedOn) { tagId ->
        changingTag = TagIdentity.changesEveryTime(tagId)
        haptics.performHapticFeedback(if (changingTag) HapticFeedbackType.Reject else HapticFeedbackType.Confirm)
        if (!changingTag) onBind(tagId)
    }
    BindTagPrompt(
        step = when {
            !switchedOn -> BindTagStep.SwitchedOff
            changingTag -> BindTagStep.ChangingTag
            else -> BindTagStep.Waiting
        },
        onOpenNfcSettings = { openNfcSettings(context) },
        onDismiss = onDismiss,
    )
}

@Composable
private fun ReadTags(switchedOn: Boolean, onTag: (String) -> Unit) {
    val activity = LocalActivity.current ?: return
    val scope = rememberCoroutineScope()
    val currentOnTag by rememberUpdatedState(onTag)
    val reader = remember(activity, scope) {
        TagReader(activity, ignoreAfterRead = true) { tagId -> scope.launch { currentOnTag(tagId) } }
    }
    LifecycleResumeEffect(reader, switchedOn) {
        if (switchedOn) reader.start()
        onPauseOrDispose { reader.stop() }
    }
}

@Composable
internal fun BindTagPrompt(step: BindTagStep, onOpenNfcSettings: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            if (step == BindTagStep.SwitchedOff || !hasRoomForIllustration()) {
                Icon(imageVector = Icons.Outlined.Nfc, contentDescription = null)
            } else {
                IllustrationImage(Illustration.ModesNfc, Modifier.size(PictureSize))
            }
        },
        title = { Text(stringResource(step.title)) },
        text = {
            Text(
                text = stringResource(step.text),
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
        },
        confirmButton = {
            if (step == BindTagStep.SwitchedOff) {
                TextButton(onClick = onOpenNfcSettings) { Text(stringResource(R.string.settings_mode_nfc_open)) }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(android.R.string.cancel)) }
        },
    )
}

private fun openNfcSettings(context: Context) {
    try {
        context.startActivity(Intent(Settings.ACTION_NFC_SETTINGS))
    } catch (_: ActivityNotFoundException) {
        context.startActivity(Intent(Settings.ACTION_SETTINGS))
    }
}

@Preview
@Composable
private fun BindTagPromptPreview() {
    DastLauncherTheme { BindTagPrompt(BindTagStep.Waiting, onOpenNfcSettings = {}, onDismiss = {}) }
}

private val PictureSize = 176.dp
