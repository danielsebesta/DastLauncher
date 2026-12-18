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

/**
 * Adding a widget: allocate an id, bind it, run the provider's configure screen when it needs one, then place it
 * (widgets spec rules 11 to 13). Every step that waits for another screen leaves a pending row in the store, so the
 * result can finish the job after the process died, and a row nobody finishes is swept on the next cold start.
 */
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
    ): WidgetBindStep {
        // Defence in depth for spec rule 29: the picker already filters Private Space out, but a stale
        // selection must never allocate, bind or save one (saving would also trip the entity require).
        if (profiles.kindOf(selection.profile) == WidgetProfileKind.PrivateSpace) {
            return WidgetBindStep.Cancelled(CancelReason.BindDenied)
        }
        val appWidgetId = runCatching { host.allocateAppWidgetId() }.getOrNull()
            ?: return WidgetBindStep.Cancelled(CancelReason.BindDenied)
        val pending = pendingPlacement(appWidgetId, selection, owner)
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
            // The provider or profile vanished after the picker listed it; consent cannot fix that.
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

    /** Cold start with no result on its way: whatever was left half-added is abandoned (widgets spec rule 13). */
    suspend fun sweepAbandoned() {
        store.list().filter { it.isPendingConfig }.forEach { pending ->
            try {
                discard(pending, CancelReason.Unknown)
            } catch (error: CancellationException) {
                throw error
            } catch (_: RuntimeException) {
                // One stuck row must not crash cold start or stop the rest of the sweep.
            }
        }
    }

    /** The bind or configure screen could not even open: undo the half-added widget. */
    suspend fun cancelPending(uuid: String) {
        pendingRow(uuid)?.let { discard(it, CancelReason.Unknown) }
    }

    suspend fun remove(uuid: String) {
        val placement = store.get(uuid) ?: return
        // Row first: if freeing the id then fails, the orphan sweep retries it. The other order can
        // leave a visible placement pointing at a deleted id.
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
            WidgetPlacementMode.Append -> store.commitIncremental(pending.uuid, replaceTargetUuid = null)
            is WidgetPlacementMode.Replace -> store.commitIncremental(pending.uuid, replaceTargetUuid = mode.targetUuid)
        } ?: return WidgetBindStep.Cancelled(CancelReason.Unknown)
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
    )
}
