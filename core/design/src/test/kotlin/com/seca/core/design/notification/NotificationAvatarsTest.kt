package com.seca.core.design.notification

import android.app.Application
import android.graphics.Bitmap
import androidx.test.core.app.ApplicationProvider
import com.seca.core.design.SecaAvatarShape
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The face a notification carries is cut to the shape the apps cut it to.
 *
 * A notification cannot clip a bitmap itself, so the shape has to be in the pixels: without
 * it the caller arrives as a square in the shade beside a cookie on the call screen.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35])
class NotificationAvatarsTest {

    private val context = ApplicationProvider.getApplicationContext<Application>()

    private fun face(shape: SecaAvatarShape): Bitmap =
        NotificationAvatars.bitmapFor(context, "Camille Durand", tone = 0, shape = shape)

    /** How much of the square the face actually covers. */
    private fun covered(bitmap: Bitmap): Int {
        var painted = 0
        for (x in 0 until bitmap.width) {
            for (y in 0 until bitmap.height) {
                if (bitmap.getPixel(x, y) ushr 24 != 0) painted++
            }
        }
        return painted
    }

    @Test
    fun `no requested shape preserves the original bitmap`() {
        val bitmap = NotificationAvatars.bitmapFor(context, "Camille Durand")
        assertEquals(255, bitmap.getPixel(0, 0) ushr 24)
    }

    @Test
    fun `a face is cut to its shape and does not arrive a square`() {
        for (shape in SecaAvatarShape.entries) {
            val bitmap = face(shape)
            val area = bitmap.width * bitmap.height
            assertTrue("$shape covers the whole square, so nothing was cut", covered(bitmap) < area)
            assertTrue("$shape left almost nothing of the face", covered(bitmap) > area / 2)
            assertEquals("$shape keeps a corner the shape has cut away", 0, bitmap.getPixel(0, 0) ushr 24)
        }
    }

    @Test
    fun `the shape the owner chose is the shape that is drawn`() {
        assertNotEquals(
            "a circle and a squircle are the same picture",
            covered(face(SecaAvatarShape.Circle)),
            covered(face(SecaAvatarShape.Squircle)),
        )
    }
}
