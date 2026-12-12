package dev.sebesta.dastlauncher.data.homerole

import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import androidx.activity.result.contract.ActivityResultContract

/** Shows the system dialog that asks the user to make DastLauncher the home app. */
class RequestHomeRole : ActivityResultContract<Unit, Unit>() {
    override fun createIntent(context: Context, input: Unit): Intent =
        context.getSystemService(RoleManager::class.java).createRequestRoleIntent(RoleManager.ROLE_HOME)

    override fun parseResult(resultCode: Int, intent: Intent?) = Unit
}
