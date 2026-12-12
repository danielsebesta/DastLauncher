package dev.sebesta.dastlauncher.core.ui

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import coil3.request.CachePolicy
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.icons.IconMask
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** App index spec rule 63: a private app's icon is asked for with the loader's memory cache switched off. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class IconImageRequestTest {
    private val context = ApplicationProvider.getApplicationContext<Application>()
    private val work = AppEntryId("com.example.mail", "com.example.mail.Main", profileSerial = 10)
    private val privateApp = work.copy(profileSerial = 11)

    @Test
    fun anIconOfThePrivateSpaceKeepsOutOfTheMemoryCache() {
        val request =
            iconImageRequest(context, privateApp, revision = 0, privateProfileSerial = 11, mask = IconMask.None)

        assertEquals(CachePolicy.DISABLED, request.memoryCachePolicy)
    }

    @Test
    fun everyOtherIconUsesTheMemoryCache() {
        assertEquals(
            CachePolicy.ENABLED,
            iconImageRequest(
                context,
                work,
                revision = 0,
                privateProfileSerial = 11,
                mask = IconMask.None,
            ).memoryCachePolicy,
        )
        assertEquals(
            CachePolicy.ENABLED,
            iconImageRequest(
                context,
                privateApp,
                revision = 0,
                privateProfileSerial = null,
                mask = IconMask.System,
            ).memoryCachePolicy,
        )
    }
}
