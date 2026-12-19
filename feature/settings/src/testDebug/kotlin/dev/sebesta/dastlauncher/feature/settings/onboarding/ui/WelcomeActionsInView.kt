package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import android.content.Context
import androidx.compose.ui.test.SemanticsNodeInteractionsProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.feature.settings.R

internal fun lookAroundLabel(): String =
    ApplicationProvider.getApplicationContext<Context>().getString(R.string.onboarding_welcome_look_around)

internal fun SemanticsNodeInteractionsProvider.scrollToLastAction(label: String) {
    val scrolling = hasText(label) and hasAnyAncestor(hasScrollAction())
    if (onAllNodes(scrolling).fetchSemanticsNodes().isNotEmpty()) onNode(scrolling).performScrollTo()
    onNodeWithText(label).assertIsDisplayed()
}
