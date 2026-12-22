package dev.sebesta.dastlauncher.data.media

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import androidx.core.graphics.createBitmap
import androidx.core.graphics.get
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CardArtworkTest {
    @Test
    fun barsAboveAndBelowAVideoAreCutOff() {
        val art = CardArtwork.of(picture(480, 360, Rect(0, 45, 480, 315)))

        assertEquals(320, art.width)
        assertTrue("height ${art.height}", art.height in 174..180)
        assertNoBarLeft(art)
    }

    @Test
    fun barsBesideAnUprightVideoAreCutOff() {
        val art = CardArtwork.of(picture(320, 180, Rect(110, 0, 210, 180)))

        assertEquals(180, art.height)
        assertTrue("width ${art.width}", art.width in 94..100)
        assertNoBarLeft(art)
    }

    @Test
    fun aFrameOnAllSidesIsCutOff() {
        val art = CardArtwork.of(picture(300, 300, Rect(30, 40, 270, 260)))

        assertTrue("${art.width} x ${art.height}", art.width in 234..240 && art.height in 214..220)
        assertNoBarLeft(art)
    }

    @Test
    fun barsWithVideoNoiseAreStillBars() {
        val source = picture(320, 240, Rect(0, 30, 320, 210), bar = Color.rgb(12, 10, 14))

        assertTrue(CardArtwork.of(source).height <= 180)
    }

    @Test
    fun aCoverWithoutBarsStaysAsItIs() {
        val source = picture(300, 300, Rect(0, 0, 300, 300))

        assertSame(source, CardArtwork.of(source))
    }

    @Test
    fun aBlackCoverStaysAsItIs() {
        val source = picture(300, 300, Rect(0, 0, 0, 0))

        assertSame(source, CardArtwork.of(source))
    }

    @Test
    fun aSmallMarkOnABlackCoverIsNotEnlarged() {
        val source = picture(300, 300, Rect(120, 120, 180, 180))

        assertSame(source, CardArtwork.of(source))
    }

    @Test
    fun aCircleOnABlackCoverIsNotEnlarged() {
        val source = picture(300, 300, Rect(0, 0, 0, 0))
        Canvas(source).drawCircle(150f, 150f, 110f, Paint().apply { color = Color.WHITE })

        assertSame(source, CardArtwork.of(source))
    }

    @Test
    fun aBarOnOneSideBelongsToTheCover() {
        val source = picture(300, 300, Rect(0, 60, 300, 300))

        assertSame(source, CardArtwork.of(source))
    }

    @Test
    fun aTinyPictureIsHandled() {
        val source = picture(1, 1, Rect(0, 0, 0, 0))

        assertSame(source, CardArtwork.of(source))
    }

    private fun picture(width: Int, height: Int, content: Rect, bar: Int = Color.BLACK): Bitmap =
        createBitmap(width, height).also { bitmap ->
            Canvas(bitmap).apply {
                drawColor(bar)
                drawRect(content, Paint().apply { color = Color.rgb(200, 90, 40) })
            }
        }

    private fun assertNoBarLeft(art: Bitmap) {
        val corners = listOf(0 to 0, art.width - 1 to 0, 0 to art.height - 1, art.width - 1 to art.height - 1)
        corners.forEach { (x, y) -> assertTrue("$x,$y", Color.red(art[x, y]) > 150) }
    }
}
