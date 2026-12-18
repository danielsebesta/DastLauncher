package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import dev.sebesta.dastlauncher.data.settings.DastButtonAction

/** TalkBack gets the swipe-up action and the quick pick as custom actions, so no gesture is needed. */
internal fun Modifier.dastButtonSemantics(
    name: String,
    tapState: String?,
    swipeLabel: String,
    chooseLabel: String,
    swipes: Boolean,
    onAction: (DastButtonAction) -> Unit,
    swipeUp: DastButtonAction,
    onChoose: () -> Unit,
): Modifier = semantics {
    contentDescription = name
    tapState?.let { stateDescription = it }
    customActions = listOfNotNull(
        CustomAccessibilityAction(swipeLabel) {
            onAction(swipeUp)
            true
        }.takeIf { swipes },
        CustomAccessibilityAction(chooseLabel) {
            onChoose()
            true
        },
    )
}
