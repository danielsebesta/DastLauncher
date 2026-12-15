package dev.sebesta.dastlauncher.feature.widgets.pin

import android.app.Activity
import dev.sebesta.dastlauncher.data.shortcuts.IncomingPinRequest

/**
 * An incoming request from another app to pin one of its widgets to home (widgets spec rules 19 to 21), as the
 * confirmation screen needs it. Nothing is written to disk until the user accepts, and what is written is the
 * placement only: provider, profile and size, never widget content.
 */
interface PinnedWidgetRequest : IncomingPinRequest {
    /**
     * Opens the provider's configure screen through the host; its answer comes back to `onActivityResult`. False
     * when there is nothing left to configure, so the caller can close instead of waiting for a screen nobody opened.
     */
    fun startConfigure(activity: Activity): Boolean

    /** The provider's configure screen returned: [configured] places the widget, anything else undoes it. */
    suspend fun finishConfigure(configured: Boolean): Boolean
}
