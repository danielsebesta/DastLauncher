package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import dev.sebesta.dastlauncher.feature.home.R

@Composable
internal fun favouriteMoveActions(
    environment: RowEnvironment,
    favouriteIndex: Int,
    favouriteCount: Int,
): List<CustomAccessibilityAction> {
    if (favouriteIndex !in 0 until favouriteCount) return emptyList()
    val moveUpLabel = stringResource(R.string.home_app_action_move_up)
    val moveDownLabel = stringResource(R.string.home_app_action_move_down)
    return remember(environment, favouriteIndex, favouriteCount, moveUpLabel, moveDownLabel) {
        buildList {
            if (favouriteIndex > 0) {
                add(
                    CustomAccessibilityAction(moveUpLabel) {
                        environment.onReorderFavourite(favouriteIndex, favouriteIndex - 1)
                        true
                    },
                )
            }
            if (favouriteIndex < favouriteCount - 1) {
                add(
                    CustomAccessibilityAction(moveDownLabel) {
                        environment.onReorderFavourite(favouriteIndex, favouriteIndex + 1)
                        true
                    },
                )
            }
        }
    }
}
