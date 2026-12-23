package dev.sebesta.dastlauncher.feature.home.returning

import android.content.ComponentName
import android.content.Intent
import android.graphics.RectF
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.Message
import android.os.Messenger
import android.os.Process
import android.os.RemoteException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.lang.reflect.Proxy

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29, 36])
class GestureNavContractTest {
    private val maps = ComponentName("com.maps", "com.maps.Main")
    private val answers = mutableListOf<Bundle>()
    private val system = Messenger(
        Handler(Looper.getMainLooper()) { message ->
            answers += message.data
            true
        },
    )

    private fun request(messenger: Messenger? = system) = Message.obtain().apply {
        what = 7
        replyTo = messenger
    }

    private fun contract(messenger: Messenger = system) =
        checkNotNull(GestureNavContract.takeFrom(homeIntent(request(messenger))))

    private fun homeIntent(callback: Message?, component: ComponentName? = maps) = Intent(Intent.ACTION_MAIN)
        .addCategory(Intent.CATEGORY_HOME)
        .putExtra(
            GestureNavContract.EXTRA_CONTRACT,
            Bundle().apply {
                putParcelable(Intent.EXTRA_COMPONENT_NAME, component)
                putParcelable(Intent.EXTRA_USER, Process.myUserHandle())
                putParcelable(GestureNavContract.EXTRA_REMOTE_CALLBACK, callback)
            },
        )

    @Test
    fun `the contract names the app and its user and is taken only once`() {
        val intent = homeIntent(request())

        val contract = checkNotNull(GestureNavContract.takeFrom(intent))

        assertEquals(maps, contract.component)
        assertEquals(Process.myUserHandle(), contract.user)
        assertNull(GestureNavContract.takeFrom(intent))
    }

    @Test
    fun `a plain home press or an incomplete contract is no contract`() {
        assertNull(GestureNavContract.takeFrom(Intent(Intent.ACTION_MAIN)))
        assertNull(GestureNavContract.takeFrom(homeIntent(callback = null)))
        assertNull(GestureNavContract.takeFrom(homeIntent(request(messenger = null))))
        assertNull(GestureNavContract.takeFrom(homeIntent(request(), component = null)))
    }

    @Test
    fun `extras of the wrong type are no contract`() {
        val intent = Intent().putExtra(
            GestureNavContract.EXTRA_CONTRACT,
            Bundle().apply {
                putString(Intent.EXTRA_COMPONENT_NAME, "maps")
                putInt(Intent.EXTRA_USER, 0)
                putString(GestureNavContract.EXTRA_REMOTE_CALLBACK, "callback")
            },
        )

        assertNull(GestureNavContract.takeFrom(intent))
        assertNull(GestureNavContract.takeFrom(Intent().putExtra(GestureNavContract.EXTRA_CONTRACT, "text")))
    }

    @Test
    @Suppress("DEPRECATION")
    fun `the answer carries the icon's place and the finish callback`() {
        val icon = RectF(40f, 900f, 184f, 1044f)

        assertTrue(contract().answer(icon, Message.obtain()))
        shadowOf(Looper.getMainLooper()).idle()

        assertEquals(icon, answers.single().getParcelable(GestureNavContract.EXTRA_ICON_POSITION))
        assertNotNull(answers.single().getParcelable(GestureNavContract.EXTRA_FINISH_CALLBACK))
    }

    @Test
    fun `an empty place is never sent`() {
        assertFalse(contract().answer(RectF(), Message.obtain()))
        shadowOf(Looper.getMainLooper()).idle()

        assertTrue(answers.isEmpty())
    }

    @Test
    fun `a system that is gone or refuses the answer is ignored`() {
        val icon = RectF(0f, 0f, 10f, 10f)

        assertFalse(contract(Messenger(failingBinder(RemoteException()))).answer(icon, Message.obtain()))
        assertFalse(contract(Messenger(failingBinder(IllegalStateException()))).answer(icon, Message.obtain()))
    }

    private fun failingBinder(failure: Exception): IBinder = Proxy.newProxyInstance(
        javaClass.classLoader,
        arrayOf(IBinder::class.java),
    ) { _, method, _ -> if (method.name == "transact") throw failure else null } as IBinder
}
