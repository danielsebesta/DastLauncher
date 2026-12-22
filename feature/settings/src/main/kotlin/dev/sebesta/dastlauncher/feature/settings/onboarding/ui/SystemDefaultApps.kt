package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.net.Uri
import android.provider.MediaStore
import android.provider.Telephony
import android.telecom.TelecomManager
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.core.common.IoDispatcher
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class SystemDefaultApps @Inject constructor(
    @ApplicationContext private val context: Context,
    @IoDispatcher private val io: CoroutineDispatcher,
) : DefaultApps {
    private val packageManager = context.packageManager

    override suspend fun forEssentials(): List<List<DefaultApp>> = withContext(io) {
        listOf(
            chosen(dialerPackage(), handlersOf(Intent(Intent.ACTION_DIAL))),
            chosen(smsPackage(), handlersOf(Intent(Intent.ACTION_SENDTO, schemeOnly("smsto")))),
            handlersOf(
                Intent(MediaStore.ACTION_IMAGE_CAPTURE),
                Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA),
            ),
            handlersOf(
                Intent(Intent.ACTION_VIEW, schemeOnly("http")).addCategory(Intent.CATEGORY_BROWSABLE),
            ),
        )
    }

    override suspend fun launchers(): Set<String> = withContext(io) {
        handlersOf(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)).mapTo(mutableSetOf()) {
            it.packageName
        }
    }

    private fun dialerPackage(): String? = runCatching {
        context.getSystemService(TelecomManager::class.java)?.defaultDialerPackage
    }.getOrNull()

    private fun smsPackage(): String? = runCatching { Telephony.Sms.getDefaultSmsPackage(context) }.getOrNull()

    private fun chosen(packageName: String?, handlers: List<DefaultApp>): List<DefaultApp> {
        if (packageName == null) return handlers
        val app = handlers.firstOrNull { it.packageName == packageName } ?: DefaultApp(packageName)
        return listOf(app) + (handlers - app)
    }

    @SuppressLint("QueryPermissionsNeeded")
    private fun handlersOf(vararg intents: Intent): List<DefaultApp> {
        val answers = intents.associateWith { intent ->
            packageManager.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY)
        }
        val chosenAmongSeveral = answers.filterValues { it.size > 1 }.keys.mapNotNull { intent ->
            packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
        }
        return (chosenAmongSeveral + answers.values.flatten().sortedByDescending { it.isPartOfTheSystem })
            .mapNotNull { it.activityInfo }
            .map { DefaultApp(it.packageName, it.name) }
            .distinct()
    }

    private val ResolveInfo.isPartOfTheSystem: Boolean
        get() = (activityInfo?.applicationInfo?.flags ?: 0) and ApplicationInfo.FLAG_SYSTEM != 0

    private fun schemeOnly(scheme: String): Uri = Uri.fromParts(scheme, "", null)
}
