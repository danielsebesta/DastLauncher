package dev.sebesta.dastlauncher.data.search.contacts

import android.content.Context
import android.content.pm.PackageManager
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.data.search.ContactsPermission
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

internal class AndroidContactsPermission @Inject constructor(
    @ApplicationContext private val context: Context,
) : ContactsPermission {
    private val state = MutableStateFlow(isGranted())

    override val granted: StateFlow<Boolean> = state

    override fun refresh() {
        state.value = isGranted()
    }

    private fun isGranted(): Boolean =
        context.checkSelfPermission(ContactsPermission.PERMISSION) == PackageManager.PERMISSION_GRANTED
}
