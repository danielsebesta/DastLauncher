package dev.sebesta.dastlauncher.data.search

import android.Manifest
import kotlinx.coroutines.flow.StateFlow

interface ContactsPermission {
    val granted: StateFlow<Boolean>

    fun refresh()

    companion object {
        const val PERMISSION: String = Manifest.permission.READ_CONTACTS
    }
}
