package dev.sebesta.dastlauncher.feature.widgets.pin

import android.app.Activity
import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.UserHandle
import androidx.core.graphics.drawable.toBitmap
import dev.sebesta.dastlauncher.data.shortcuts.PinAccept
import dev.sebesta.dastlauncher.data.shortcuts.PinProfileKind
import dev.sebesta.dastlauncher.data.shortcuts.PinRequestKind
import dev.sebesta.dastlauncher.data.widgets.WidgetPinDestination
import dev.sebesta.dastlauncher.data.widgets.WidgetProfileKind
import dev.sebesta.dastlauncher.data.widgets.WidgetProviderIdentity
import dev.sebesta.dastlauncher.data.widgets.WidgetSurface
import dev.sebesta.dastlauncher.feature.widgets.bind.BackgroundActivityOptions
import dev.sebesta.dastlauncher.feature.widgets.bind.WidgetConfigurePolicy
import dev.sebesta.dastlauncher.feature.widgets.bind.WidgetProfiles
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacement
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacementStore
import dev.sebesta.dastlauncher.feature.widgets.host.WidgetHostGateway
import dev.sebesta.dastlauncher.feature.widgets.host.WidgetHostIds
import dev.sebesta.dastlauncher.feature.widgets.resize.WidgetResizePolicy
import kotlinx.coroutines.CancellationException
import java.util.UUID

/**
 * One widget another app asked to pin. Accepting allocates a host id, lets the system bind the widget to it, saves the
 * placement as pending and starts the provider's configure screen; the placement becomes visible only once that
 * screen returns (widgets spec rules 20 and 21). A refused or abandoned request leaves nothing behind.
 */
@Suppress("TooManyFunctions")
internal class PlatformPinnedWidgetRequest(
    private val info: AppWidgetProviderInfo,
    private val profile: UserHandle,
    private val acceptor: WidgetPinAcceptor,
    private val profiles: WidgetProfiles,
    private val host: WidgetHostGateway,
    private val store: WidgetPlacementStore,
    private val context: Context,
) : PinnedWidgetRequest {
    private var pending: WidgetPlacement? = null

    override val kind = PinRequestKind.AppWidget
    override val packageName: String = info.provider.packageName
    override val itemId: String = info.provider.className
    override val profileKind: PinProfileKind = profiles.kindOf(profile).toPinProfile()
    override val profileSerial: Long = profiles.serialOf(profile) ?: 0L
    override val label: String =
        runCatching { info.loadLabel(context.packageManager) }.getOrNull()?.toString().orEmpty()
    override val requestingAppLabel: String = appLabel()

    override fun isValid(): Boolean = acceptor.isValid()

    override fun icon(sizePx: Int): Bitmap? = try {
        context.packageManager.getApplicationIcon(packageName).toBitmap(sizePx, sizePx)
    } catch (_: PackageManager.NameNotFoundException) {
        null
    } catch (_: RuntimeException) {
        null
    }

    override suspend fun accept(destination: WidgetPinDestination?): PinAccept {
        // The widget page is refused on purpose (parity conflict 12), so home is the only destination.
        if (destination != null && destination != WidgetPinDestination.HomeInline) return PinAccept.Refused
        // Re-check at accept time (spec rule 29): classification at read time is not enough, and saving
        // a Private Space placement would trip the entity require and crash the confirmation screen.
        if (profiles.kindOf(profile) == WidgetProfileKind.PrivateSpace) return PinAccept.Refused
        val appWidgetId = runCatching { host.allocateAppWidgetId() }.getOrNull()
            ?: return PinAccept.Refused
        if (!acceptor.accept(appWidgetId)) {
            deleteIdBestEffort(appWidgetId)
            return PinAccept.Refused
        }
        val row = placement(appWidgetId)
        try {
            store.save(row)
        } catch (error: CancellationException) {
            throw error
        } catch (_: RuntimeException) {
            deleteIdBestEffort(appWidgetId)
            return PinAccept.Refused
        }
        pending = row
        return if (WidgetConfigurePolicy.requiresConfiguration(info)) {
            PinAccept.Configure(appWidgetId)
        } else if (commit(row)) {
            PinAccept.Accepted
        } else {
            discard(row)
            PinAccept.Refused
        }
    }

    override fun startConfigure(activity: Activity): Boolean {
        val appWidgetId = pending?.appWidgetId ?: return false
        // The configure activity can vanish or its profile lock between accept and launch; that is a
        // refused pin, not a crash. The pending row is swept on the next cold start.
        return runCatching {
            host.startConfigureActivity(
                activity = activity,
                appWidgetId = appWidgetId,
                requestCode = WidgetHostIds.REQUEST_CONFIGURE,
                options = BackgroundActivityOptions.forConfigureLaunch(),
            )
        }.isSuccess
    }

    override suspend fun finishConfigure(configured: Boolean): Boolean {
        val row = pending ?: return false
        if (configured && commit(row)) return true
        discard(row)
        return false
    }

    /** A widget joins the home slot the user already has rather than pushing it out (widgets spec rule 20). */
    private suspend fun commit(row: WidgetPlacement): Boolean {
        val homeTaken = store.list().any {
            it.surface == WidgetSurface.HomeInline && !it.isPendingConfig && it.uuid != row.uuid
        }
        val commit = if (homeTaken) {
            store.commitIncremental(row.uuid, replaceTargetUuid = null)
        } else {
            store.commit(row.uuid)
        } ?: return false
        pending = null
        commit.replaced.forEach { replaced -> replaced.appWidgetId?.let(::deleteIdBestEffort) }
        return true
    }

    private suspend fun discard(row: WidgetPlacement) {
        try {
            store.delete(row.uuid)
        } finally {
            row.appWidgetId?.let(::deleteIdBestEffort)
            pending = null
        }
    }

    private fun deleteIdBestEffort(appWidgetId: Int) {
        runCatching { host.deleteAppWidgetId(appWidgetId) }
    }

    private fun placement(appWidgetId: Int): WidgetPlacement {
        val density = context.resources.displayMetrics.density
        return WidgetPlacement(
            uuid = UUID.randomUUID().toString(),
            appWidgetId = appWidgetId,
            provider = WidgetProviderIdentity(info.provider.packageName, info.provider.className),
            profileKind = profiles.kindOf(profile),
            profileSerial = profiles.serialOf(profile),
            surface = WidgetSurface.HomeInline,
            heightDp = WidgetResizePolicy.initialHeightDp(info, safeWindowHeightDp(density), density),
            savedLabel = label,
            isPendingConfig = true,
        )
    }

    private fun safeWindowHeightDp(density: Float): Int =
        (context.resources.displayMetrics.heightPixels / density).toInt()

    private fun appLabel(): String = try {
        val manager = context.packageManager
        manager.getApplicationLabel(manager.getApplicationInfo(packageName, 0)).toString()
    } catch (_: PackageManager.NameNotFoundException) {
        label
    } catch (_: RuntimeException) {
        label
    }

    /** The labels can name a Private Space app, so nothing but the profile is printed. */
    override fun toString(): String = "PlatformPinnedWidgetRequest(profileKind=$profileKind)"
}

private fun WidgetProfileKind.toPinProfile(): PinProfileKind = when (this) {
    WidgetProfileKind.Personal -> PinProfileKind.Personal
    WidgetProfileKind.Work -> PinProfileKind.Work
    WidgetProfileKind.PrivateSpace -> PinProfileKind.Private
}
