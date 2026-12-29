package dev.sebesta.dastlauncher

import android.app.Activity
import android.content.ComponentName
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import dev.sebesta.dastlauncher.home.BUILD_MARK_OFF_ALIAS

class BuildMarkToggleActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val alias = ComponentName(packageName, BUILD_MARK_OFF_ALIAS)
        val hidden =
            packageManager.getComponentEnabledSetting(alias) == PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        val next = if (hidden) {
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED
        } else {
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        }
        packageManager.setComponentEnabledSetting(alias, next, PackageManager.DONT_KILL_APP)
        val message = if (hidden) R.string.build_mark_shown else R.string.build_mark_hidden
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        finish()
    }
}
