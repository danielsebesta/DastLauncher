package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsNavigationRow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.model.NoticeChannelRule
import dev.sebesta.dastlauncher.core.model.NoticeOptions
import dev.sebesta.dastlauncher.core.model.NoticeRule
import dev.sebesta.dastlauncher.core.model.NoticeRuleChange
import dev.sebesta.dastlauncher.core.ui.notifications.NoticeRuleDialog
import dev.sebesta.dastlauncher.core.ui.notifications.ruleLabel
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.SettingsEvent
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting
import dev.sebesta.dastlauncher.core.ui.R as UiR

@Composable
internal fun NotificationRulesRow(apps: List<NoticeOptions>, onEvent: (SettingsEvent) -> Unit) {
    var open by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<String?>(null) }
    var query by remember { mutableStateOf("") }
    SettingsCardGroup {
        setting(SearchableSetting.NotificationRules) {
            SettingsNavigationRow(
                title = stringResource(UiR.string.ui_rules_title),
                enabled = apps.isNotEmpty(),
                onClick = { open = true },
                showChevron = true,
            )
        }
    }
    if (!open) return
    val app = apps.find { it.packageName == selected }
    if (app == null) {
        RuleAppPicker(
            apps,
            query,
            onQuery = { query = it },
            onReset = { onEvent(SettingsEvent.NotificationRuleChanged(it)) },
            onSelect = { selected = it.packageName },
            onDismiss = {
                open = false
                selected = null
                query = ""
            },
        )
    } else {
        NoticeRuleDialog(
            target = app,
            onChange = { onEvent(SettingsEvent.NotificationRuleChanged(it)) },
            onDismiss = { selected = null },
        )
    }
}

@Composable
private fun RuleAppPicker(
    apps: List<NoticeOptions>,
    query: String,
    onQuery: (String) -> Unit,
    onSelect: (NoticeOptions) -> Unit,
    onReset: (NoticeRuleChange) -> Unit,
    onDismiss: () -> Unit,
) {
    val customizedAtOpen = remember {
        apps.filter { it.appRule != NoticeRule.Default || it.hasChannelRules }.mapTo(mutableSetOf()) { it.packageName }
    }
    val filtered = remember(apps, query) {
        val term = query.trim()
        apps.filter { app ->
            app.appName.contains(term, true) || app.packageName.contains(term, true) ||
                app.channels.any { it.name?.contains(term, true) == true }
        }
            .sortedBy { it.packageName !in customizedAtOpen }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(UiR.string.ui_rules_title)) },
        text = {
            Column {
                OutlinedTextField(
                    value = query,
                    onValueChange = onQuery,
                    label = { Text(stringResource(UiR.string.ui_rules_search)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                LazyColumn(Modifier.weight(1f, fill = false)) {
                    if (filtered.isEmpty()) {
                        item {
                            Text(
                                stringResource(R.string.rule_no_matches),
                                modifier = Modifier.padding(vertical = Spacing.Medium),
                            )
                        }
                    }
                    filtered.forEach { app ->
                        item(key = app.packageName) {
                            SettingsNavigationRow(
                                title = app.appName,
                                summary = stringResource(app.appRule.ruleLabel()),
                                onClick = { onSelect(app) },
                                showChevron = true,
                            )
                        }
                        itemsIndexed(app.channels, key = { _, channel -> channel.key }) { index, channel ->
                            ChannelException(app, channel, index, onReset)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(UiR.string.ui_rules_close)) }
        },
    )
}

@Composable
private fun ChannelException(
    app: NoticeOptions,
    channel: NoticeChannelRule,
    index: Int,
    onReset: (NoticeRuleChange) -> Unit,
) {
    val name = channel.name ?: stringResource(R.string.rule_channel_number, index + 1)
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = Spacing.Large, bottom = Spacing.Small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(name, style = MaterialTheme.typography.titleSmall)
            Text(
                stringResource(channel.rule.ruleLabel()),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        IconButton(onClick = {
            onReset(NoticeRuleChange(app, NoticeRule.Default, wholeApp = false, resetChannel = channel))
        }) {
            Icon(Icons.Filled.Close, stringResource(R.string.rule_reset_channel, name))
        }
    }
}

@Preview
@Composable
private fun NotificationRulesRowPreview() {
    DastLauncherTheme { NotificationRulesRow(listOf(NoticeOptions("chat", "Chat"))) {} }
}
