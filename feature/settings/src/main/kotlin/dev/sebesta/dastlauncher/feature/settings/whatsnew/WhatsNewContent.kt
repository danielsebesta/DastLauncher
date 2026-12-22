package dev.sebesta.dastlauncher.feature.settings.whatsnew

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.shape.toShape
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.onboarding.ui.WizardPrimaryAction
import dev.sebesta.dastlauncher.feature.settings.ui.SettingsCardGroup

@Composable
internal fun WhatsNewContent(state: WhatsNewState, onClose: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().navigationBarsPadding()) {
        WhatsNewHeader(state.versionName, onClose)
        Column(
            modifier = Modifier
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState())
                .padding(vertical = Spacing.Small),
            verticalArrangement = Arrangement.spacedBy(Spacing.Large),
        ) {
            if (state.latest.isEmpty()) EmptyNotes()
            Sections(state.latest)
            if (state.earlier.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.whats_new_earlier),
                    modifier = Modifier
                        .padding(start = Spacing.Large, top = Spacing.Small, end = Spacing.Large)
                        .semantics { heading() },
                    style = MaterialTheme.typography.titleLarge,
                )
                Sections(state.earlier)
            }
        }
        WizardPrimaryAction(
            label = stringResource(R.string.whats_new_done),
            onClick = onClose,
            modifier = Modifier.padding(horizontal = Spacing.Large, vertical = Spacing.Medium),
        )
    }
}

@Composable
private fun WhatsNewHeader(versionName: String, onClose: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = Spacing.Large, end = Spacing.ExtraSmall),
        horizontalArrangement = Arrangement.spacedBy(Spacing.Medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(Sizes.AppIconLarge)
                .background(MaterialTheme.colorScheme.primary, AppIconShape.SoftBurst.toShape()),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.AutoAwesome,
                contentDescription = null,
                modifier = Modifier.size(Sizes.RowIcon),
                tint = MaterialTheme.colorScheme.onPrimary,
            )
        }
        Text(
            text = stringResource(R.string.whats_new_in, versionName),
            modifier = Modifier.weight(1f).semantics { heading() },
            style = MaterialTheme.typography.headlineSmall,
        )
        IconButton(onClick = onClose) {
            Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.whats_new_close))
        }
    }
}

@Composable
private fun Sections(blocks: List<ChangelogBlock>) {
    val sections = remember(blocks) { ChangelogSection.of(blocks) }
    sections.forEach { section ->
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.Small)) {
            section.title?.let { title ->
                Text(
                    text = title,
                    modifier = Modifier.padding(horizontal = Spacing.Large).semantics { heading() },
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            SettingsCardGroup {
                section.entries.forEach { entry -> unindexed { Change(entry) } }
            }
        }
    }
}

@Composable
private fun Change(spans: List<ChangelogSpan>) {
    Text(
        text = buildAnnotatedString {
            spans.forEach { span ->
                if (span.bold) withStyle(Bold) { append(span.text) } else append(span.text)
            }
        },
        modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.Large, vertical = Spacing.Medium),
        style = MaterialTheme.typography.bodyLarge,
    )
}

private val Bold = SpanStyle(fontWeight = FontWeight.Bold)

@Composable
private fun EmptyNotes() {
    Text(
        text = stringResource(R.string.whats_new_empty),
        modifier = Modifier.padding(horizontal = Spacing.Large),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun WhatsNewContentPreview() {
    DastLauncherTheme {
        Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
            WhatsNewContent(
                WhatsNewState(
                    versionName = "0.1.5",
                    latest = ChangelogMarkdown.parse(
                        listOf("## New", "- **Setup guide** with live demos", "## Fixed", "- Bluetooth")
                            .joinToString("\n"),
                    ),
                ),
                onClose = {},
            )
        }
    }
}
