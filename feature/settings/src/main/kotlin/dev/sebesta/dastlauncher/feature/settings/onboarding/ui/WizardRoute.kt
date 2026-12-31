package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.sebesta.dastlauncher.data.homerole.openHomeAppSettings
import dev.sebesta.dastlauncher.data.homerole.rememberHomeRoleRequest
import dev.sebesta.dastlauncher.data.notifications.NotificationAccessPages
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.WizardEvent
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.WizardOrigin
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.WizardState
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.WizardStep

@Composable
internal fun WizardRoute(
    state: WizardState,
    onEvent: (WizardEvent) -> Unit,
    onRefresh: () -> Unit,
    onHomeAnswer: () -> Unit,
    homeDemo: @Composable (description: String, modifier: Modifier) -> Unit,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier,
    look: WizardLookViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val apps by look.apps.collectAsStateWithLifecycle()
    val shape by look.shape.collectAsStateWithLifecycle()
    val requestHome = rememberHomeRoleRequest(onReturn = onHomeAnswer)
    val requestAccess = rememberAccessRequest(
        onGrant = onRefresh,
        onRefuse = { kind, asksInSettings -> onEvent(WizardEvent.AccessRefused(kind, asksInSettings)) },
    )
    val restore = rememberWizardRestore(onRestore = { onEvent(WizardEvent.BackupRestored) })
    val advance = { if (state.isLast) onFinish() else onEvent(WizardEvent.Continued) }
    val leave = onFinish.takeIf { state.revisit }
    BackHandler(enabled = state.position > 0 || state.revisit) {
        if (state.position > 0) onEvent(WizardEvent.WentBack) else onFinish()
    }
    WizardFrame(
        state = state,
        onBack = { onEvent(WizardEvent.WentBack) },
        onClose = leave,
        modifier = modifier,
    ) { step ->
        when (step) {
            WizardStep.Welcome -> WelcomeStep(advance, homeDemo)

            WizardStep.Origin -> OriginStep(
                origin = state.origin,
                restoreStopped = restore.stopped,
                onChoose = { onEvent(WizardEvent.OriginChosen(it)) },
                onRestore = restore.start,
                onContinue = advance,
            )

            WizardStep.Gestures -> GesturesStep(apps, advance)

            WizardStep.Look -> LookStep(shape, apps, look::choose, advance)

            WizardStep.HomeApp -> HomeAppStep(
                state = state,
                onRequestHome = { if (state.opensHomeSettings) context.openHomeAppSettings() else requestHome() },
                onTryFirst = { onEvent(WizardEvent.HomePutOff) },
                onContinue = advance,
            )

            WizardStep.Access -> AccessStep(
                state = state,
                onAllow = { access ->
                    onEvent(WizardEvent.AccessWanted(access.kind))
                    requestAccess(access)
                },
                onPutOff = { onEvent(WizardEvent.AccessPutOff(it)) },
                onOpenAppInfo = { context.openFirst(listOf(NotificationAccessPages.appInfo(context))) },
                onContinue = advance,
            )

            WizardStep.Favourites ->
                FavouritePickerRoute(fromOtherLauncher = state.origin == WizardOrigin.OtherLauncher, onDone = advance)
        }
    }
}
