package dev.sebesta.dastlauncher.data.shortcuts

import android.graphics.Bitmap

/**
 * One request from another app to pin a shortcut to the home screen, read from the system's confirm intent. The
 * platform's `PinItemRequest` is final, so this is the seam tests replace.
 *
 * Nothing here is written to disk. Implementations override `toString()` so a label never reaches a log.
 */
interface IncomingPinRequest {
    /** The package of the shortcut's app. */
    val packageName: String

    /** The shortcut id the app published. */
    val itemId: String

    val profileKind: PinProfileKind
    val profileSerial: Long

    /** The shortcut's short label. */
    val label: String

    /** The name of the app that owns the shortcut, which is the app asking for the pin. */
    val requestingAppLabel: String

    /** False once the system cancelled the request or the app withdrew it. */
    fun isValid(): Boolean

    /** The shortcut's icon as a circle, [sizePx] wide. Null when it has none. */
    fun icon(sizePx: Int): Bitmap?

    /** Accepts the request. False when the system refused it. */
    fun accept(): Boolean
}
