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

/** The last button of the welcome screen: on screen means the whole button block is. */
internal fun lookAroundLabel(): String =
    ApplicationProvider.getApplicationContext<Context>().getString(R.string.onboarding_welcome_look_around)

/**
 * Brings the button labelled [label] into view and checks it shows. Pinned actions need no scroll; when the page
 * scrolls as one column (the actions would take more than half the window), it is scrolled to first.
 */
internal fun SemanticsNodeInteractionsProvider.scrollToLastAction(label: String) {
    val scrolling = hasText(label) and hasAnyAncestor(hasScrollAction())
    if (onAllNodes(scrolling).fetchSemanticsNodes().isNotEmpty()) onNode(scrolling).performScrollTo()
    onNodeWithText(label).assertIsDisplayed()
}
