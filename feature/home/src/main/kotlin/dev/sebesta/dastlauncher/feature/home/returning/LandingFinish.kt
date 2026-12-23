package dev.sebesta.dastlauncher.feature.home.returning

import android.os.Handler
import android.os.Looper
import android.os.Message
import android.os.Messenger
import kotlinx.coroutines.CompletableDeferred

internal class LandingFinish {
    private var landing = 0
    private var finished = CompletableDeferred<Unit>()

    private val messenger = Messenger(
        Handler(Looper.getMainLooper()) { message ->
            if (message.what == landing) finished.complete(Unit)
            true
        },
    )

    fun expect() {
        landing++
        finished = CompletableDeferred()
    }

    fun message(): Message = Message.obtain().apply {
        what = landing
        replyTo = messenger
    }

    suspend fun await() = finished.await()
}
