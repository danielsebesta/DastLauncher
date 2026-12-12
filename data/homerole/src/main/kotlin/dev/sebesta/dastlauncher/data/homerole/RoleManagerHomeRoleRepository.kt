package dev.sebesta.dastlauncher.data.homerole

import android.app.role.RoleManager
import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class RoleManagerHomeRoleRepository @Inject constructor(
    @ApplicationContext context: Context,
) : HomeRoleRepository {
    private val roleManager = context.getSystemService(RoleManager::class.java)
    private val homeRoleHeld = MutableStateFlow(isHomeRoleHeld())

    override val isHomeApp: Flow<Boolean> = homeRoleHeld.asStateFlow()

    override fun refresh() {
        homeRoleHeld.value = isHomeRoleHeld()
    }

    private fun isHomeRoleHeld(): Boolean = roleManager.isRoleHeld(RoleManager.ROLE_HOME)
}
