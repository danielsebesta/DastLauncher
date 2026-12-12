package dev.sebesta.dastlauncher.data.search

import android.Manifest
import kotlinx.coroutines.flow.StateFlow

/**
 * Whether search may read contacts. The user can take the permission away at any time, so the provider asks again on
 * every run and search's permission card follows [granted] (rules 68 and section 3 of the spec).
 */
interface ContactsPermission {
    val granted: StateFlow<Boolean>

    /** Reads the permission again: after the system dialog, or on returning from the device settings. */
    fun refresh()

    companion object {
        /** The runtime permission contacts need; the screen asks for it when the card's Allow is pressed. */
        const val PERMISSION: String = Manifest.permission.READ_CONTACTS
    }
}
