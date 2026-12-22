package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.WallpaperSample
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.shape.rememberMorphingIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.WizardState
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.WizardStep

@Composable
internal fun HomeAppStep(
    state: WizardState,
    onRequestHome: () -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val refused = !state.isHomeApp && state.homeDeclines > 0
    WizardPage(
        title = stringResource(if (state.isHomeApp) R.string.wizard_home_done_title else R.string.wizard_home_title),
        text = stringResource(if (state.isHomeApp) R.string.wizard_home_done_text else R.string.wizard_home_text),
        modifier = modifier,
        demo = { HomeBadge(state.isHomeApp) },
        actions = {
            if (state.isHomeApp) {
                WizardPrimaryAction(stringResource(R.string.wizard_continue), onContinue)
            } else {
                WizardPrimaryAction(
                    stringResource(
                        if (state.opensHomeSettings) R.string.wizard_home_settings else R.string.wizard_home_set,
                    ),
                    onRequestHome,
                )
                if (state.revisit) WizardSecondaryAction(stringResource(R.string.wizard_continue), onContinue)
            }
        },
    ) {
        if (refused) HomeHelp()
    }
}

@Composable
private fun HomeHelp() {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.tertiaryContainer,
        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
    ) {
        Column(
            Modifier.padding(Spacing.Large),
            verticalArrangement = Arrangement.spacedBy(Spacing.ExtraSmall),
        ) {
            Text(stringResource(R.string.wizard_home_help_title), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.wizard_home_help_text), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun HomeBadge(done: Boolean) {
    val scheme = MaterialTheme.colorScheme
    val color by animateColorAsState(
        targetValue = if (done) scheme.primary else scheme.secondaryContainer,
        animationSpec = MaterialTheme.motionScheme.slowEffectsSpec<Color>(),
        label = "home badge colour",
    )
    val shape = rememberMorphingIconShape(if (done) AppIconShape.SoftBurst else AppIconShape.Squircle)
    val effects = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    val spatial = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    WallpaperSample(Modifier.fillMaxSize().clearAndSetSemantics { }) {
        Box(
            Modifier.align(Alignment.Center).size(Sizes.BrandLogo * BADGE_SCALE).background(color, shape),
            contentAlignment = Alignment.Center,
        ) {
            AnimatedContent(
                targetState = done,
                transitionSpec = {
                    fadeIn(effects) + scaleIn(spatial, initialScale = ICON_FROM) togetherWith
                        fadeOut(effects) + scaleOut(effects, targetScale = ICON_FROM)
                },
                label = "home badge icon",
            ) { isDone ->
                Icon(
                    imageVector = if (isDone) Icons.Outlined.Check else Icons.Outlined.Home,
                    contentDescription = null,
                    modifier = Modifier.size(Sizes.EmptyStateIcon),
                    tint = if (isDone) scheme.onPrimary else scheme.onSecondaryContainer,
                )
            }
        }
    }
}

private const val BADGE_SCALE = 1.3f
private const val ICON_FROM = 0.6f

@Preview(widthDp = 360, heightDp = 760)
@Composable
private fun HomeAppStepPreview() {
    DastLauncherTheme {
        Surface { HomeAppStep(WizardState(step = WizardStep.HomeApp, homeDeclines = 1), {}, {}) }
    }
}

@Preview(widthDp = 360, heightDp = 760)
@Composable
private fun HomeAppStepDonePreview() {
    DastLauncherTheme {
        Surface { HomeAppStep(WizardState(step = WizardStep.HomeApp, isHomeApp = true), {}, {}) }
    }
}
