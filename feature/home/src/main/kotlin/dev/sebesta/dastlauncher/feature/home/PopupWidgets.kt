package dev.sebesta.dastlauncher.feature.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.sebesta.dastlauncher.data.widgets.PopupWidgetOwner
import kotlinx.coroutines.flow.StateFlow

/**
 * What home needs from the widget host for the widgets that live inside popups (parity W7 and W8): which owners
 * already hold one, which can be offered one, the picker scoped to an owner, and the slot that draws it. The app
 * module fills it from `feature:widgets`; home itself never talks to the widget host.
 */
@Stable
class PopupWidgets(
    placements: StateFlow<Set<String>>,
    providerOwners: StateFlow<Set<String>>,
    /** Opens the widget picker filtered to [owner]'s providers; a folder sees every provider. */
    val openPicker: (PopupWidgetOwner) -> Unit,
    /** Draws [owner]'s widget, or nothing while it has none. The popup caps the height. */
    val slot: @Composable (PopupWidgetOwner) -> Unit,
) {
    private val placedKeys = placements
    private val publishingKeys = providerOwners

    /** True while [owner]'s popup holds a committed widget. */
    @Composable
    fun hasWidget(owner: PopupWidgetOwner): Boolean =
        placedKeys.collectAsStateWithLifecycle().value.contains(owner.key)

    /**
     * True when the "Add widget" row may show: the owner's app publishes a widget, or — for a folder, which picks
     * from every provider — any app does.
     */
    @Composable
    fun offersWidgets(owner: PopupWidgetOwner): Boolean {
        val owners = publishingKeys.collectAsStateWithLifecycle().value
        return when (owner) {
            is PopupWidgetOwner.App -> owner.key in owners
            is PopupWidgetOwner.Folder -> owners.isNotEmpty()
        }
    }
}
