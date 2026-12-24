package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.MoveDown
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.ConnectedButtonGroup
import dev.sebesta.dastlauncher.core.designsystem.component.WallpaperSample
import dev.sebesta.dastlauncher.core.designsystem.illustration.Illustration
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.onboarding.ui.demo.GestureDemo
import dev.sebesta.dastlauncher.feature.settings.onboarding.ui.demo.GestureLesson
import dev.sebesta.dastlauncher.feature.settings.onboarding.ui.demo.LookDemo
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.WizardOrigin

@Composable
internal fun WelcomeStep(
    onContinue: () -> Unit,
    homeDemo: @Composable (description: String, modifier: Modifier) -> Unit,
    modifier: Modifier = Modifier,
) {
    val description = stringResource(R.string.wizard_welcome_demo)
    WizardPage(
        title = stringResource(R.string.wizard_welcome_title),
        text = stringResource(R.string.wizard_welcome_text),
        modifier = modifier,
        demo = { homeDemo(description, Modifier.fillMaxSize()) },
        actions = { WizardPrimaryAction(stringResource(R.string.wizard_start), onContinue) },
    ) {
        Text(
            text = stringResource(R.string.wizard_welcome_offline),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
internal fun OriginStep(
    origin: WizardOrigin?,
    restoreStopped: Boolean,
    onChoose: (WizardOrigin) -> Unit,
    onRestore: () -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    WizardPage(
        title = stringResource(R.string.wizard_origin_title),
        text = stringResource(R.string.wizard_origin_text),
        modifier = modifier,
        picture = Illustration.Welcome,
        actions = {
            WizardPrimaryAction(stringResource(R.string.wizard_continue), onContinue, enabled = origin != null)
        },
    ) {
        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(Spacing.Small)) {
            ChoiceCard(
                icon = Icons.Outlined.AutoAwesome,
                title = stringResource(R.string.wizard_origin_fresh),
                text = stringResource(R.string.wizard_origin_fresh_text),
                selected = origin == WizardOrigin.Fresh,
                onClick = { onChoose(WizardOrigin.Fresh) },
            )
            ChoiceCard(
                icon = Icons.Outlined.MoveDown,
                title = stringResource(R.string.wizard_origin_other),
                text = stringResource(R.string.wizard_origin_other_text),
                selected = origin == WizardOrigin.OtherLauncher,
                onClick = { onChoose(WizardOrigin.OtherLauncher) },
                details = stringResource(R.string.wizard_origin_other_details),
            )
            ChoiceCard(
                icon = Icons.Outlined.Restore,
                title = stringResource(R.string.wizard_origin_backup),
                text = stringResource(R.string.wizard_origin_backup_text),
                selected = origin == WizardOrigin.Restored,
                onClick = onRestore,
            )
        }
        if (restoreStopped) {
            Text(
                text = stringResource(R.string.wizard_origin_nothing_restored),
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
internal fun GesturesStep(apps: List<AppEntry>, onContinue: () -> Unit, modifier: Modifier = Modifier) {
    var lesson by rememberSaveable { mutableStateOf(GestureLesson.Tap) }
    var chosen by rememberSaveable { mutableStateOf(false) }
    val title = stringResource(lesson.title)
    val text = stringResource(lesson.text)
    WizardPage(
        title = stringResource(R.string.wizard_gestures_title),
        text = text,
        modifier = modifier,
        textLines = GESTURE_TEXT_LINES,
        demo = {
            GestureDemo(
                lesson = lesson,
                apps = apps,
                onFinish = { if (!chosen) lesson = lesson.next },
                description = "$title. $text",
                modifier = Modifier.fillMaxSize(),
            )
        },
        actions = { WizardPrimaryAction(stringResource(R.string.wizard_continue), onContinue) },
    ) {
        ConnectedButtonGroup(
            options = GestureLesson.entries,
            selected = lesson,
            onSelect = {
                chosen = true
                lesson = it
            },
            label = { stringResource(it.title) },
            compact = true,
        )
    }
}

private const val GESTURE_TEXT_LINES = 2

@Composable
internal fun LookStep(
    shape: AppIconShape,
    apps: List<AppEntry>,
    onShapeChange: (AppIconShape) -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    WizardPage(
        title = stringResource(R.string.wizard_look_title),
        text = stringResource(R.string.wizard_look_text),
        modifier = modifier,
        demo = { LookDemo(shape, apps, stringResource(R.string.wizard_look_demo), Modifier.fillMaxSize()) },
        actions = { WizardPrimaryAction(stringResource(R.string.wizard_continue), onContinue) },
    ) {
        IconShapePicker(shape, onShapeChange)
    }
}

@Preview(widthDp = 360, heightDp = 760)
@Composable
private fun WelcomeStepPreview() {
    DastLauncherTheme { Surface { WelcomeStep({}, { _, demo -> WallpaperSample(demo) {} }) } }
}

@Preview(widthDp = 360, heightDp = 760)
@Composable
private fun OriginStepPreview() {
    DastLauncherTheme { Surface { OriginStep(WizardOrigin.OtherLauncher, false, {}, {}, {}) } }
}

@Preview(widthDp = 360, heightDp = 760)
@Composable
private fun GesturesStepPreview() {
    DastLauncherTheme { Surface { GesturesStep(emptyList(), {}) } }
}

@Preview(widthDp = 360, heightDp = 760)
@Composable
private fun LookStepPreview() {
    DastLauncherTheme { Surface { LookStep(AppIconShape.SoftBurst, emptyList(), {}, {}) } }
}
