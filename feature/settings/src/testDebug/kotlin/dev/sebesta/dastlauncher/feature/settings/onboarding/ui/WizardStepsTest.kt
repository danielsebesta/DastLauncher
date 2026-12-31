package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.AccessDecision
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.AccessKind
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.AccessState
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.RestrictedGuide
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.WizardOrigin
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.WizardState
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.WizardStep
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w393dp-h852dp-xhdpi")
internal class WizardStepsTest {
    @get:Rule
    val compose = createComposeRule()

    private val calls = mutableListOf<String>()

    private fun text(@StringRes id: Int): String = ApplicationProvider.getApplicationContext<Context>().getString(id)

    private fun button(@StringRes id: Int) = compose.onNodeWithText(text(id))

    @Test
    fun theHomeStepOffersNoWayPastIt() {
        compose.setContent {
            DastLauncherTheme {
                HomeAppStep(
                    state = WizardState(step = WizardStep.HomeApp),
                    onRequestHome = { calls += "request" },
                    onTryFirst = { calls += "try" },
                    onContinue = { calls += "continue" },
                )
            }
        }

        button(R.string.wizard_continue).assertDoesNotExist()
        button(R.string.wizard_home_set).performClick()
        button(R.string.wizard_home_try).performClick()

        assertEquals(listOf("request", "try"), calls)
    }

    @Test
    fun theOriginNeedsAChoice() {
        compose.setContent {
            DastLauncherTheme { OriginStep(null, false, { calls += it.name }, { calls += "restore" }, {}) }
        }

        button(R.string.wizard_continue).assertIsNotEnabled()
        button(R.string.wizard_origin_other).performClick()
        button(R.string.wizard_origin_backup).performClick()

        assertEquals(listOf("OtherLauncher", "restore"), calls)
    }

    @Test
    fun theOtherLauncherChoiceSaysWhatHappensNext() {
        compose.setContent { DastLauncherTheme { OriginStep(WizardOrigin.OtherLauncher, false, {}, {}, {}) } }

        button(R.string.wizard_origin_other).assertIsSelected()
        button(R.string.wizard_origin_other_details).assertExists()
        button(R.string.wizard_continue).assertIsEnabled()
    }

    @Test
    fun anUndecidedAccessKeepsContinueLocked() {
        show(AccessState(AccessKind.Calendar))

        button(R.string.wizard_continue).assertIsNotEnabled()
        button(R.string.wizard_access_not_now).performClick()
        button(R.string.wizard_access_allow).performClick()

        assertEquals(listOf("off Calendar", "allow Calendar"), calls)
    }

    @Test
    fun aWaitingAccessShowsTheGuideForRestrictedSettings() {
        show(
            AccessState(
                AccessKind.Notifications,
                decision = AccessDecision.Wanted,
                attempts = 1,
                guide = RestrictedGuide.Likely,
            ),
        )

        button(R.string.wizard_continue).assertIsNotEnabled()
        compose.onNodeWithText(
            text(dev.sebesta.dastlauncher.core.ui.R.string.ui_notification_access_step_info),
        ).performScrollTo().performClick()

        assertEquals(listOf("info"), calls)
    }

    @Test
    fun decidedAccessesUnlockContinue() {
        show(
            AccessState(AccessKind.Notifications, granted = true),
            AccessState(AccessKind.Usage, decision = AccessDecision.NotNow),
        )

        button(R.string.wizard_continue).assertIsEnabled()
        compose.onAllNodesWithText(text(R.string.wizard_access_allow)).assertCountIsZero()
        compose.onAllNodesWithText(text(R.string.wizard_access_use_after_all)).onFirst().performClick()

        assertEquals(listOf("allow Usage"), calls)
    }

    private fun androidx.compose.ui.test.SemanticsNodeInteractionCollection.assertCountIsZero() =
        assertEquals(0, fetchSemanticsNodes().size)

    private fun show(vararg access: AccessState) = compose.setContent {
        DastLauncherTheme {
            AccessStep(
                state = WizardState(step = WizardStep.Access, origin = WizardOrigin.Fresh, access = access.toList()),
                onAllow = { calls += "allow ${it.kind}" },
                onPutOff = { calls += "off $it" },
                onOpenAppInfo = { calls += "info" },
                onContinue = { calls += "continue" },
            )
        }
    }
}
