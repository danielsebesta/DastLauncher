package dev.sebesta.dastlauncher.data.media

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import dev.sebesta.dastlauncher.core.model.AppDisplayName
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.AppIndexStatus
import dev.sebesta.dastlauncher.core.model.ProfileKind

internal class MediaProfileResolver(
    private val context: Context,
) {
    private var index: AppIndex? = null

    fun onIndex(value: AppIndex) {
        index = value
    }

    fun availability(): MediaProfileAvailability =
        MediaProfileAvailability(
            workProfileAvailable = index?.profiles?.none { it.kind != ProfileKind.Personal && it.isPaused } ?: true,
            privateSpaceAvailable = index?.privateSpace?.isLocked != true,
        )

    fun isAvailable(kind: ProfileKind): Boolean =
        when (kind) {
            ProfileKind.Personal -> true

            ProfileKind.Work,
            ProfileKind.Clone,
            -> availability().workProfileAvailable

            ProfileKind.Private -> availability().privateSpaceAvailable
        }

    fun profileKindOf(packageName: String): ProfileKind {
        val value = index ?: return ProfileKind.Personal
        if (value.privateSpace?.entries?.any { it.id.packageName == packageName } == true) {
            return ProfileKind.Private
        }
        val kinds =
            value.profiles
                .filter { profile -> value.entriesOf(packageName, profile.serial).isNotEmpty() }
                .map { it.kind }
                .toSet()
        return kinds.minOrNull() ?: ProfileKind.Personal
    }

    fun isIndexReady(): Boolean = index?.status == AppIndexStatus.Ready

    fun isListedOutsidePrivateSpace(packageName: String): Boolean =
        profileKindOf(packageName) != ProfileKind.Private &&
            index?.entries.orEmpty().any {
                it.id.packageName == packageName && it.profileKind != ProfileKind.Private
            }

    fun appLabelOf(packageName: String): String {
        val value = index
        if (value != null) {
            val entry =
                value.entries.firstOrNull { it.id.packageName == packageName && it.profileKind == ProfileKind.Personal }
                    ?: value.entries.firstOrNull { it.id.packageName == packageName }
                    ?: value.privateSpace?.entries?.firstOrNull { it.id.packageName == packageName }
            entry?.label?.let { return AppDisplayName.of(it, packageName) }
        }
        return runCatching {
            val info = applicationInfo(packageName)
            AppDisplayName.of(context.packageManager.getApplicationLabel(info), packageName, info.className)
        }.getOrDefault(AppDisplayName.fromPackage(packageName))
    }

    @Suppress("DEPRECATION")
    private fun applicationInfo(packageName: String): ApplicationInfo =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.getApplicationInfo(
                packageName,
                PackageManager.ApplicationInfoFlags.of(0),
            )
        } else {
            context.packageManager.getApplicationInfo(packageName, 0)
        }
}
