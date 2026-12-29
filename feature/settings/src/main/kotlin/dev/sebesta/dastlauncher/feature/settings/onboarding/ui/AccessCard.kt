package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.motion.confirmationMotion
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.ui.notifications.RestrictedSettingsGuide
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.AccessDecision
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.AccessKind
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.AccessState
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.RestrictedGuide

@Composable
internal fun AccessCard(
    state: AccessState,
    onAllow: () -> Unit,
    onPutOff: () -> Unit,
    onOpenAppInfo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val look = state.kind.look
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(
            modifier = Modifier
                .animateContentSize(MaterialTheme.motionScheme.defaultSpatialSpec())
                .padding(Spacing.Large),
            verticalArrangement = Arrangement.spacedBy(Spacing.Small),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.Large)) {
                AccessIcon(state)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.ExtraSmall)) {
                    Text(stringResource(look.title), style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = stringResource(
                            when {
                                state.granted -> R.string.wizard_access_granted
                                state.decision == AccessDecision.NotNow -> R.string.wizard_access_put_off
                                else -> look.text
                            },
                        ),
                        modifier = Modifier.semantics { if (state.settled) liveRegion = LiveRegionMode.Polite },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            when {
                state.granted -> Unit

                state.decision == AccessDecision.NotNow ->
                    TextButton(onClick = onAllow, modifier = Modifier.align(Alignment.End)) {
                        Text(stringResource(R.string.wizard_access_use_after_all))
                    }

                else -> AccessButtons(state, onAllow, onPutOff)
            }
            if (state.waiting) RestrictedHelp(state, onAllow, onOpenAppInfo)
        }
    }
}

@Composable
private fun AccessIcon(state: AccessState) {
    val scheme = MaterialTheme.colorScheme
    val container by animateColorAsState(
        if (state.granted) scheme.primary else scheme.secondaryContainer,
        MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "access icon",
    )
    Box(Modifier.size(Sizes.AppIcon).background(container, CircleShape), contentAlignment = Alignment.Center) {
        Icon(
            imageVector = if (state.granted) Icons.Outlined.Check else state.kind.look.icon,
            contentDescription = null,
            modifier = Modifier.size(Sizes.RowIcon).confirmationMotion(state.granted),
            tint = if (state.granted) scheme.onPrimary else scheme.onSecondaryContainer,
        )
    }
}

@Composable
private fun AccessButtons(state: AccessState, onAllow: () -> Unit, onPutOff: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.ExtraSmall)) {
        if (state.waiting) {
            Text(
                text = stringResource(R.string.wizard_access_waiting),
                modifier = Modifier.padding(start = TextInset).semantics { liveRegion = LiveRegionMode.Polite },
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.error,
            )
        }
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.Small, Alignment.End),
        ) {
            TextButton(onClick = onPutOff) { Text(stringResource(R.string.wizard_access_not_now)) }
            Button(onClick = onAllow) {
                Text(stringResource(if (state.waiting) R.string.wizard_access_retry else R.string.wizard_access_allow))
            }
        }
    }
}

private val TextInset = Sizes.AppIcon + Spacing.Large

@Composable
private fun RestrictedHelp(state: AccessState, onAllow: () -> Unit, onOpenAppInfo: () -> Unit) {
    if (state.guide == RestrictedGuide.NotNeeded) return
    var open by rememberSaveable { mutableStateOf(state.guide == RestrictedGuide.Likely) }
    if (!open) {
        TextButton(onClick = { open = true }) { Text(stringResource(R.string.wizard_access_blocked)) }
    } else if (state.kind == AccessKind.Notifications) {
        RestrictedSettingsGuide(onOpenAccess = onAllow, onOpenAppInfo = onOpenAppInfo, pictured = false)
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.ExtraSmall)) {
            Text(
                text = stringResource(R.string.wizard_access_restricted),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            TextButton(onClick = onOpenAppInfo) { Text(stringResource(R.string.wizard_access_app_info)) }
        }
    }
}

@Preview(widthDp = 360)
@Composable
private fun AccessCardPreview() {
    DastLauncherTheme {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.Small)) {
            AccessCard(AccessState(AccessKind.Calendar), {}, {}, {})
            AccessCard(AccessState(AccessKind.Bluetooth, granted = true), {}, {}, {})
            AccessCard(AccessState(AccessKind.Usage, decision = AccessDecision.NotNow), {}, {}, {})
        }
    }
}

@Preview(widthDp = 360)
@Composable
private fun AccessCardRestrictedPreview() {
    DastLauncherTheme {
        AccessCard(
            AccessState(
                AccessKind.Notifications,
                decision = AccessDecision.Wanted,
                attempts = 1,
                guide = RestrictedGuide.Likely,
            ),
            {},
            {},
            {},
        )
    }
}
