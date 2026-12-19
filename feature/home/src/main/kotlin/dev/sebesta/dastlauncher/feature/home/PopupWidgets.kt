package dev.sebesta.dastlauncher.feature.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.sebesta.dastlauncher.data.widgets.PopupWidgetOwner
import kotlinx.coroutines.flow.StateFlow

@Stable
class PopupWidgets(
    placements: StateFlow<Set<String>>,
    providerOwners: StateFlow<Set<String>>,
    val openPicker: (PopupWidgetOwner) -> Unit,
    val slot: @Composable (PopupWidgetOwner) -> Unit,
) {
    private val placedKeys = placements
    private val publishingKeys = providerOwners

    @Composable
    fun hasWidget(owner: PopupWidgetOwner): Boolean =
        placedKeys.collectAsStateWithLifecycle().value.contains(owner.key)

    @Composable
    fun offersWidgets(owner: PopupWidgetOwner): Boolean {
        val owners = publishingKeys.collectAsStateWithLifecycle().value
        return when (owner) {
            is PopupWidgetOwner.App -> owner.key in owners
            is PopupWidgetOwner.Folder -> owners.isNotEmpty()
        }
    }
}
