package com.seca.core.design

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.seca.core.design.color.hue
import com.seca.core.design.color.darkSchemeFor
import com.seca.core.design.color.lightSchemeFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * What the colours a theme was given are drawn as.
 *
 * The one thing worth holding down: a colour picked is a colour worn. Choosing a vivid green and
 * getting a pastel one is what made the picker feel like it did not listen, and the accent used
 * to be built at a fixed lightness whatever was chosen.
 */
class SecaPaletteColoursTest {

    private fun theme(primary: SecaSeed, secondary: SecaSeed = primary, tertiary: SecaSeed = primary) =
        SecaCustomPalette(
            seeds = SecaSeeds(
                primary = primary,
                secondary = secondary,
                tertiary = tertiary,
                neutral1 = SecaSeed(primary.hue, NEUTRAL_STARTING_CHROMA, STARTING_LIGHTNESS),
                neutral2 = SecaSeed(primary.hue, NEUTRAL_STARTING_CHROMA * 2, STARTING_LIGHTNESS),
            ),
        )

    @Test
    fun `the accent is the colour that was picked, not a shade of it`() {
        val vivid = SecaSeed(hue = 120f, chroma = 1f, lightness = 0.5f)

        val scheme = lightSchemeFor(theme(vivid), SecaAppIdentity.Contacts)

        assertEquals(Color.hsl(120f, 1f, 0.5f), scheme.primary)
        assertEquals(Color.hsl(120f, 1f, 0.5f), scheme.secondary)
    }

    @Test
    fun `the second and third colours are their own`() {
        val scheme = lightSchemeFor(
            theme(
                primary = SecaSeed(210f, 0.9f, 0.45f),
                secondary = SecaSeed(120f, 0.9f, 0.5f),
                tertiary = SecaSeed(300f, 0.9f, 0.55f),
            ),
            SecaAppIdentity.Contacts,
        )

        // A hue read back out of pixels is a degree or so off its own arithmetic.
        assertEquals(210f, scheme.primary.hue(), 1f)
        assertEquals(120f, scheme.secondary.hue(), 1f)
        assertEquals(300f, scheme.tertiary.hue(), 1f)
    }

    @Test
    fun `a theme written when the dials existed cannot close the app`() {
        // An older version had one saturation for everything, up to 1.5, and that multiplier
        // reached Color.hsl: `HSL (214.0, 1.35, 0.78) must be in range` took the app down.
        val old = SecaCustomPalette(
            seeds = SecaSeeds(
                primary = SecaSeed(214f, 0.9f, 0.56f),
                secondary = SecaSeed(128f, 0.8f, 0.5f),
                tertiary = SecaSeed(322f, 0.7f, 0.5f),
                neutral1 = SecaSeed(200f, 0.12f, 0.5f),
                neutral2 = SecaSeed(160f, 0.24f, 0.5f),
            ),
            accentChroma = 1.5f,
            backgroundChroma = 1.5f,
            backgroundBrightness = 1.5f,
        )

        lightSchemeFor(old, SecaAppIdentity.Contacts)
        darkSchemeFor(old, SecaAppIdentity.Contacts)
    }

    @Test
    fun `whatever is picked, what is written on it can be read`() {
        for (lightness in listOf(LIGHTNESS_MIN, 0.4f, STARTING_LIGHTNESS, 0.7f, LIGHTNESS_MAX)) {
            val scheme = lightSchemeFor(
                theme(SecaSeed(120f, 1f, lightness)),
                SecaAppIdentity.Contacts,
            )

            val contrast = contrast(scheme.primary, scheme.onPrimary)
            assertTrue("at $lightness the text scores $contrast", contrast >= 4.5f)
        }
    }

    private fun contrast(a: Color, b: Color): Float {
        val first = a.luminance()
        val second = b.luminance()
        return (maxOf(first, second) + 0.05f) / (minOf(first, second) + 0.05f)
    }
}
