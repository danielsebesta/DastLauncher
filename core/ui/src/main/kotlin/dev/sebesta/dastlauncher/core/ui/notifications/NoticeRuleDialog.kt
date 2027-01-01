package dev.sebesta.dastlauncher.core.ui.notifications

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsRadioRow
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsSwitchRow
import dev.sebesta.dastlauncher.core.designsystem.haptics.DastHaptic
import dev.sebesta.dastlauncher.core.designsystem.haptics.rememberDastHaptics
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.model.NoticeOptions
import dev.sebesta.dastlauncher.core.model.NoticeRule
import dev.sebesta.dastlauncher.core.model.NoticeRuleChange
import dev.sebesta.dastlauncher.core.model.NoticeSnooze
import dev.sebesta.dastlauncher.core.ui.R

@Composable
fun rememberNoticeMenu(
    options: NoticeOptions?,
    onSnooze: ((NoticeSnooze) -> Unit)? = null,
    onChange: (NoticeRuleChange) -> Unit,
): (() -> Unit)? {
    if (options == null) return null
    var shown by remember(options.packageName, options.channelId) { mutableStateOf(false) }
    if (shown) NoticeRuleDialog(options, onChange, onDismiss = { shown = false }, onSnooze = onSnooze)
    return { shown = true }
}

@Composable
fun NoticeRuleButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    IconButton(onClick = onClick, modifier = modifier) {
        Icon(
            Icons.Filled.MoreVert,
            stringResource(R.string.ui_rules_title),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun NoticeRuleDialog(
    target: NoticeOptions,
    onChange: (NoticeRuleChange) -> Unit,
    onDismiss: () -> Unit,
    onSnooze: ((NoticeSnooze) -> Unit)? = null,
) {
    var choosingTime by remember(target.packageName, target.channelId) { mutableStateOf(false) }
    if (choosingTime && onSnooze != null) {
        SnoozeDialog(
            onSelect = {
                onSnooze(it)
                onDismiss()
            },
            onBack = { choosingTime = false },
        )
        return
    }
    val context = LocalContext.current
    val feedback = rememberDastHaptics()
    var whole by remember(target.packageName, target.channelId) { mutableStateOf(target.channelId == null) }
    val apply: (NoticeRuleChange) -> Unit = {
        onChange(it)
        feedback.perform(DastHaptic.Snap)
        onDismiss()
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(target.appName, maxLines = 2, overflow = TextOverflow.Ellipsis) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                if (onSnooze != null) {
                    TextButton(onClick = { choosingTime = true }) { Text(stringResource(R.string.ui_snooze)) }
                }
                if (target.channelId != null) {
                    SettingsSwitchRow(
                        title = stringResource(R.string.ui_rules_whole_app),
                        summary = if (whole) null else target.channelName ?: stringResource(R.string.ui_rules_channel),
                        checked = whole,
                        onCheckedChange = { whole = it },
                    )
                }
                RuleChoices(target, whole, apply)
                if (whole && target.hasChannelRules) {
                    TextButton(onClick = { apply(NoticeRuleChange(target, target.appRule, true, true)) }) {
                        Text(stringResource(R.string.ui_rules_reset))
                    }
                }
                TextButton(onClick = { context.openNoticeSettings(target, whole) }) {
                    Text(stringResource(R.string.ui_rules_system))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.ui_rules_close)) }
        },
    )
}

@Composable
private fun RuleChoices(target: NoticeOptions, whole: Boolean, apply: (NoticeRuleChange) -> Unit) {
    val protected = !whole && target.appRule == NoticeRule.Normal
    val selected = if (whole) target.appRule else target.channelRule
    val hint = when {
        protected -> R.string.ui_rules_protected
        !target.collectionEnabled -> R.string.ui_rules_disabled
        else -> R.string.ui_rules_description
    }
    Column {
        Text(
            stringResource(hint),
            modifier = Modifier.padding(vertical = Spacing.Small),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (!protected) {
            Column(Modifier.selectableGroup()) {
                NoticeRule.entries.forEach { rule ->
                    SettingsRadioRow(
                        title = stringResource(rule.ruleLabel()),
                        selected = selected == rule,
                        enabled = rule != NoticeRule.Summary || target.collectionEnabled,
                        onClick = { apply(NoticeRuleChange(target, rule, whole)) },
                    )
                }
            }
        }
    }
}

fun NoticeRule.ruleLabel(): Int = when (this) {
    NoticeRule.Default -> R.string.ui_rules_default
    NoticeRule.Normal -> R.string.ui_rules_normal
    NoticeRule.Summary -> R.string.ui_rules_summary
    NoticeRule.Hide -> R.string.ui_rules_hide
}

private fun Context.openNoticeSettings(target: NoticeOptions, whole: Boolean) {
    val app = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, target.packageName)
    val intent = if (whole) {
        app
    } else {
        Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS)
            .putExtra(Settings.EXTRA_APP_PACKAGE, target.packageName)
            .putExtra(Settings.EXTRA_CHANNEL_ID, target.channelId)
    }
    runCatching { startActivity(intent) }.recoverCatching { startActivity(app) }
        .recoverCatching { startActivity(Intent(Settings.ACTION_SETTINGS)) }.getOrNull()
}

@Preview
@Composable
private fun NoticeRuleDialogPreview() {
    DastLauncherTheme {
        NoticeRuleButton({})
        NoticeRuleDialog(NoticeOptions("chat", "Chat", "general", "News", collectionEnabled = true), {}, {})
    }
}
