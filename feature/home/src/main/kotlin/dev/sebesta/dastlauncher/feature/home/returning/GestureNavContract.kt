package dev.sebesta.dastlauncher.feature.home.returning

import android.content.ComponentName
import android.content.Intent
import android.graphics.RectF
import android.os.Bundle
import android.os.Message
import android.os.Parcelable
import android.os.RemoteException
import android.os.UserHandle
import android.view.SurfaceControl
import androidx.core.os.BundleCompat

internal class GestureNavContract private constructor(
    val component: ComponentName,
    val user: UserHandle,
    private val request: Message,
) {
    fun answer(iconOnScreen: RectF, onFinished: Message, icon: SurfaceControl? = null): Boolean {
        if (iconOnScreen.isEmpty) return false
        val answer = Message.obtain().apply {
            copyFrom(request)
            data = Bundle().apply {
                putParcelable(EXTRA_ICON_POSITION, iconOnScreen)
                putParcelable(EXTRA_ICON_SURFACE, icon)
                putParcelable(EXTRA_FINISH_CALLBACK, onFinished)
            }
        }
        return try {
            request.replyTo.send(answer)
            true
        } catch (_: RemoteException) {
            false
        } catch (_: RuntimeException) {
            false
        }
    }

    companion object {
        const val EXTRA_CONTRACT = "gesture_nav_contract_v1"
        const val EXTRA_REMOTE_CALLBACK = "android.intent.extra.REMOTE_CALLBACK"
        const val EXTRA_ICON_POSITION = "gesture_nav_contract_icon_position"
        const val EXTRA_ICON_SURFACE = "gesture_nav_contract_surface_control"
        const val EXTRA_FINISH_CALLBACK = "gesture_nav_contract_finish_callback"

        fun readFrom(intent: Intent): GestureNavContract? = try {
            intent.getBundleExtra(EXTRA_CONTRACT)?.let(::contractOf)
        } catch (_: RuntimeException) {
            null
        }

        fun takeFrom(intent: Intent): GestureNavContract? = readFrom(intent).also {
            try {
                intent.removeExtra(EXTRA_CONTRACT)
            } catch (_: RuntimeException) {
                return null
            }
        }

        private fun contractOf(extras: Bundle): GestureNavContract? {
            val component = extras.parcelable<ComponentName>(Intent.EXTRA_COMPONENT_NAME)
            val user = extras.parcelable<UserHandle>(Intent.EXTRA_USER)
            val callback = extras.parcelable<Message>(EXTRA_REMOTE_CALLBACK)
            if (component == null || user == null || callback?.replyTo == null) return null
            return GestureNavContract(component, user, callback)
        }

        private inline fun <reified T : Parcelable> Bundle.parcelable(key: String): T? =
            BundleCompat.getParcelable(this, key, T::class.java)
    }
}
