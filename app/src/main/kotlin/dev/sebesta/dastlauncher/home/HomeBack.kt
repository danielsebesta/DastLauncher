package dev.sebesta.dastlauncher.home

import androidx.activity.ComponentActivity
import androidx.activity.addCallback
import androidx.lifecycle.lifecycleScope
import dev.sebesta.dastlauncher.data.homerole.HomeRoleRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal fun ComponentActivity.keepBackWhileHomeApp(homeRole: dagger.Lazy<HomeRoleRepository>) {
    val backStaysHome = onBackPressedDispatcher.addCallback(this) {}
    lifecycleScope.launch {
        withContext(Dispatchers.Default) { homeRole.get() }.isHomeApp.collect { backStaysHome.isEnabled = it }
    }
}
