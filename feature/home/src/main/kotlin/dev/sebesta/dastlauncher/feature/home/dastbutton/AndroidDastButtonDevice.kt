package dev.sebesta.dastlauncher.feature.home.dastbutton

import android.content.Context
import android.hardware.camera2.CameraAccessException
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.Handler
import android.os.Looper
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.data.settings.DastButtonAction
import dev.sebesta.dastlauncher.feature.home.gesture.LockAccessibilityService
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

/**
 * The torch through `CameraManager.setTorchMode`, which needs no camera permission, followed by a `TorchCallback`;
 * the system-app actions through `PackageManager` against the manifest's queries; the lock through the one
 * accessibility service home already uses.
 */
internal class AndroidDastButtonDevice @Inject constructor(
    @ApplicationContext private val context: Context,
) : DastButtonDevice {
    private val cameras: CameraManager? = context.getSystemService(CameraManager::class.java)

    private val torchId: String? by lazy { cameras?.let(::findTorch) }

    override val torch: Flow<TorchState>
        get() {
            val manager = cameras ?: return flowOf(TorchState())
            val id = torchId ?: return flowOf(TorchState())
            return callbackFlow {
                val callback = object : CameraManager.TorchCallback() {
                    override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
                        if (cameraId == id) trySend(TorchState(available = true, on = enabled))
                    }

                    override fun onTorchModeUnavailable(cameraId: String) {
                        if (cameraId == id) trySend(TorchState(available = false, on = false))
                    }
                }
                manager.registerTorchCallback(callback, Handler(Looper.getMainLooper()))
                awaitClose { manager.unregisterTorchCallback(callback) }
            }.distinctUntilChanged()
        }

    override fun setTorch(on: Boolean): Boolean {
        val manager = cameras ?: return false
        val id = torchId ?: return false
        return try {
            manager.setTorchMode(id, on)
            true
        } catch (_: CameraAccessException) {
            false
        } catch (_: IllegalArgumentException) {
            false
        }
    }

    override fun capabilities(): DastButtonCapabilities {
        val missing = buildSet {
            if (torchId == null) add(DastButtonAction.Flashlight)
            if (!LockAccessibilityService.isEnabled(context)) add(DastButtonAction.LockScreen)
            SystemAppIntents.actions.filterNotTo(this, ::resolves)
        }
        return DastButtonCapabilities(missing)
    }

    private fun resolves(action: DastButtonAction): Boolean {
        val intent = SystemAppIntents.forQuery(action) ?: return true
        return context.packageManager.queryIntentActivities(intent, 0).isNotEmpty()
    }

    /** The back camera's flash when there is one, else any camera with a flash unit. */
    private fun findTorch(manager: CameraManager): String? = try {
        val withFlash = manager.cameraIdList.filter { id ->
            manager.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
        }
        withFlash.firstOrNull { id ->
            manager.getCameraCharacteristics(id).get(CameraCharacteristics.LENS_FACING) ==
                CameraCharacteristics.LENS_FACING_BACK
        } ?: withFlash.firstOrNull()
    } catch (_: CameraAccessException) {
        null
    }
}
