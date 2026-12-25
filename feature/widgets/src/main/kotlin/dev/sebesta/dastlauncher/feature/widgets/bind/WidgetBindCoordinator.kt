/*
 * Adapted from Vulcan Launcher's WidgetFlow (MIT, Copyright (c) 2026 Krishnanunni R): the order of allocate, bind,
 * configure and place, deleting the widget id when the user backs out, and keeping what is needed to finish after the
 * process died while the other app's screen was open. Rewritten around Room placements instead of a preferences
 * string, with the provider and profile read back from the saved row so no in-memory state is needed.
 */
package dev.sebesta.dastlauncher.feature.widgets.bind

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Intent
import dev.sebesta.dastlauncher.data.widgets.PopupWidgetOwner
import dev.sebesta.dastlauncher.data.widgets.WidgetProfileKind
import dev.sebesta.dastlauncher.data.widgets.WidgetProviderIdentity
import dev.sebesta.dastlauncher.data.widgets.WidgetSurface
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacement
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacementStore
import dev.sebesta.dastlauncher.feature.widgets.host.WidgetHostGateway
import dev.sebesta.dastlauncher.feature.widgets.host.WidgetSizeReport
import kotlinx.coroutines.CancellationException
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
@Suppress("TooManyFunctions")
internal class WidgetBindCoordinator @Inject constructor(
    private val host: WidgetHostGateway,
    private val manager: WidgetManagerGateway,
    private val store: WidgetPlacementStore,
    private val profiles: WidgetProfiles,
) {
    suspend fun begin(
        selection: ProviderSelection,
        widthDp: Int,
        mode: WidgetPlacementMode = WidgetPlacementMode.ReplaceAll,
        owner: PopupWidgetOwner? = null,
        template: WidgetPlacement? = null,
    ): WidgetBindStep {
        if (profiles.kindOf(selection.profile) == WidgetProfileKind.PrivateSpace) {
            return WidgetBindStep.Cancelled(CancelReason.BindDenied)
        }
        val appWidgetId = runCatching { host.allocateAppWidgetId() }.getOrNull()
            ?: return WidgetBindStep.Cancelled(CancelReason.BindDenied)
        val pending = pendingPlacement(appWidgetId, selection, owner, template)
        try {
            store.save(pending)
        } catch (error: CancellationException) {
            throw error
        } catch (_: RuntimeException) {
            deleteIdBestEffort(appWidgetId)
            return WidgetBindStep.Cancelled(CancelReason.BindDenied)
        }
        val provider = selection.info.provider
        val options = WidgetSizeReport.options(widthDp.toFloat(), selection.heightDp.toFloat())
        val bound = runCatching {
            manager.bindAppWidgetIdIfAllowed(appWidgetId, selection.profile, provider, options)
        }.getOrElse {
            return discard(pending, CancelReason.BindDenied)
        }
        return if (bound) {
            afterBind(pending, selection.info, mode)
        } else {
            WidgetBindStep.AskBindConsent(
                uuid = pending.uuid,
                intent = Intent(AppWidgetManager.ACTION_APPWIDGET_BIND)
                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, provider)
                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER_PROFILE, selection.profile)
                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_OPTIONS, options),
            )
        }
    }

    suspend fun beginSetUp(target: WidgetPlacement, provider: InstalledProvider, widthDp: Int): WidgetBindStep = begin(
        selection = ProviderSelection(provider.info, provider.profile, target.savedLabel, target.heightDp),
        widthDp = widthDp,
        mode = WidgetPlacementMode.Replace(target.uuid),
        owner = target.hostAppKey?.let(PopupWidgetOwner::fromKey),
        template = target,
    )

    suspend fun rebindStale(stale: WidgetPlacement, provider: InstalledProvider, widthDp: Int): Boolean {
        val fresh = runCatching { host.allocateAppWidgetId() }.getOrNull() ?: return false
        val options = WidgetSizeReport.options(widthDp.toFloat(), stale.heightDp.toFloat())
        val bound = runCatching {
            manager.bindAppWidgetIdIfAllowed(fresh, provider.profile, provider.info.provider, options)
        }.getOrDefault(false)
        val silent = bound && !WidgetConfigurePolicy.requiresConfiguration(provider.info)
        if (!silent) deleteIdBestEffort(fresh)
        store.rebind(stale.uuid, if (silent) fresh else null)
        stale.appWidgetId?.let(::deleteIdBestEffort)
        return silent
    }

    suspend fun onBindResult(
        uuid: String,
        resultCode: Int,
        mode: WidgetPlacementMode = WidgetPlacementMode.ReplaceAll,
    ): WidgetBindStep {
        val pending = pendingRow(uuid) ?: return WidgetBindStep.Cancelled(CancelReason.Unknown)
        val info = pending.appWidgetId?.let { appWidgetId ->
            runCatching { manager.getAppWidgetInfo(appWidgetId) }.getOrNull()
        }
        return if (resultCode == Activity.RESULT_OK && info != null) {
            afterBind(pending, info, mode)
        } else {
            discard(pending, CancelReason.BindDenied)
        }
    }

    suspend fun onConfigureResult(
        uuid: String,
        resultCode: Int,
        mode: WidgetPlacementMode = WidgetPlacementMode.ReplaceAll,
    ): WidgetBindStep {
        val pending = pendingRow(uuid) ?: return WidgetBindStep.Cancelled(CancelReason.Unknown)
        return if (resultCode ==
            Activity.RESULT_OK
        ) {
            place(pending, mode)
        } else {
            discard(pending, CancelReason.ConfigureCancelled)
        }
    }

    suspend fun sweepAbandoned() {
        store.list().filter { it.isPendingConfig }.forEach { pending ->
            try {
                discard(pending, CancelReason.Unknown)
            } catch (error: CancellationException) {
                throw error
            } catch (_: RuntimeException) {
            }
        }
    }

    suspend fun cancelPending(uuid: String) {
        pendingRow(uuid)?.let { discard(it, CancelReason.Unknown) }
    }

    suspend fun remove(uuid: String) {
        val placement = store.get(uuid) ?: return
        store.delete(uuid)
        placement.appWidgetId?.let(::deleteIdBestEffort)
    }

    private suspend fun afterBind(
        pending: WidgetPlacement,
        info: AppWidgetProviderInfo,
        mode: WidgetPlacementMode,
    ): WidgetBindStep = if (WidgetConfigurePolicy.requiresConfiguration(info)) {
        WidgetBindStep.Configure(pending.uuid, checkNotNull(pending.appWidgetId))
    } else {
        place(pending, mode)
    }

    private suspend fun place(pending: WidgetPlacement, mode: WidgetPlacementMode): WidgetBindStep {
        val commit = when (mode) {
            WidgetPlacementMode.ReplaceAll -> store.commit(pending.uuid)

            WidgetPlacementMode.Append, is WidgetPlacementMode.StackWith ->
                store.commitIncremental(pending.uuid, replaceTargetUuid = null)

            is WidgetPlacementMode.Replace -> store.commitIncremental(pending.uuid, replaceTargetUuid = mode.targetUuid)
        } ?: return WidgetBindStep.Cancelled(CancelReason.Unknown)
        if (mode is WidgetPlacementMode.StackWith) store.stackTogether(mode.anchorUuid, pending.uuid)
        commit.replaced.forEach { old -> old.appWidgetId?.let(::deleteIdBestEffort) }
        return WidgetBindStep.Placed(commit)
    }

    private suspend fun discard(pending: WidgetPlacement, reason: CancelReason): WidgetBindStep {
        try {
            store.delete(pending.uuid)
        } finally {
            pending.appWidgetId?.let(::deleteIdBestEffort)
        }
        return WidgetBindStep.Cancelled(reason)
    }

    private fun deleteIdBestEffort(appWidgetId: Int) {
        runCatching { host.deleteAppWidgetId(appWidgetId) }
    }

    private suspend fun pendingRow(uuid: String): WidgetPlacement? = store.get(uuid)?.takeIf { it.isPendingConfig }

    private fun pendingPlacement(
        appWidgetId: Int,
        selection: ProviderSelection,
        owner: PopupWidgetOwner?,
        template: WidgetPlacement?,
    ) = WidgetPlacement(
        uuid = UUID.randomUUID().toString(),
        appWidgetId = appWidgetId,
        provider = WidgetProviderIdentity(selection.info.provider.packageName, selection.info.provider.className),
        profileKind = profiles.kindOf(selection.profile),
        profileSerial = profiles.serialOf(selection.profile),
        surface = if (owner == null) WidgetSurface.HomeInline else WidgetSurface.AppSheet,
        heightDp = selection.heightDp,
        savedLabel = selection.label,
        isPendingConfig = true,
        hostAppKey = owner?.key,
        fullWidth = template?.fullWidth == true,
        fillsScreen = template?.fillsScreen == true,
        replacesClock = template?.replacesClock == true,
    )
}
