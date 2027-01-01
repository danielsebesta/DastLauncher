package dev.sebesta.dastlauncher.data.shortcuts

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DrawablePictureTest {
    @Test
    fun aSymbolOnAPlainCircleIsNotAPicture() {
        val pixels = IntArray(1_000) { index ->
            when {
                index < 200 -> 0
                index < 800 -> WHITE
                index < 920 -> DARK
                else -> EDGE
            }
        }

        assertFalse(hasManyColours(pixels))
    }

    @Test
    fun aPhotoIsAPicture() {
        val pixels = IntArray(4_096) { index ->
            val red = index % 16 * 16
            val green = index / 16 % 16 * 16
            val blue = index / 256 * 16
            OPAQUE or (red shl 16) or (green shl 8) or blue
        }

        assertTrue(hasManyColours(pixels))
    }

    @Test
    fun anEmptyImageIsNotAPicture() {
        assertFalse(hasManyColours(IntArray(100)))
    }

    private companion object {
        const val OPAQUE = 0xFF shl 24
        const val WHITE = OPAQUE or 0xF5F5F5
        const val DARK = OPAQUE or 0x202020
        const val EDGE = OPAQUE or 0x808080
    }
}
