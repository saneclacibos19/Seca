package com.seca.core.design

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * How a palette is written down.
 *
 * This text goes between the three apps and into backups, so it has to be read back as what
 * was written — including by a version that knew only the four named palettes, which is why a
 * name still reads as a name, and by one that knew only one hue, which is why `mix:` is read.
 */
class SecaPaletteSpecTest {

    private val mixed = SecaCustomPalette(
        seeds = SecaSeeds(
            primary = SecaSeed(214f, 0.9f, 0.45f),
            secondary = SecaSeed(128f, 0.8f, 0.6f),
            tertiary = SecaSeed(322f, 0.7f, 0.5f),
            neutral1 = SecaSeed(200f, 0.12f, 0.5f),
            neutral2 = SecaSeed(160f, 0.24f, 0.5f),
        ),
        iconHue = 47f,
        accentChroma = 1.2f,
        backgroundChroma = 0.6f,
        backgroundBrightness = 1.25f,
    )

    @Test
    fun `a named palette is written as its name`() {
        assertEquals("Ocean", SecaPalette.Ocean.stored())
        assertEquals(SecaPalette.Ocean, secaPaletteOf("Ocean"))
    }

    @Test
    fun `a mixed palette comes back as the same five colours, icon and dials`() {
        assertEquals(mixed, secaPaletteOf(mixed.stored()))
    }

    @Test
    fun `an icon hue left alone follows the first colour`() {
        val read = secaPaletteOf(mixed.copy(iconHue = null).stored()) as SecaCustomPalette

        assertNull(read.iconHue)
        assertEquals(214f, read.launcherHue())
    }

    @Test
    fun `a palette mixed before there were five colours is still read`() {
        val read = secaPaletteOf("mix:214:0.8") as SecaCustomPalette

        assertEquals(214f, read.baseHue)
        assertEquals(0.8f, read.chroma)
        assertEquals(0.8f, read.seeds.secondary.chroma)
    }

    @Test
    fun `a theme written before colours had a lightness of their own still reads`() {
        val legacy = "mix2;-;1.0;1.0;1.0;214.0:0.9:0.06;128.0:0.8:0.0;322.0:0.7:0.0;200.0:0.12:0.0;160.0:0.24:0.0"

        val read = secaPaletteOf(legacy) as SecaCustomPalette

        // What that number used to mean was a nudge of the ladder, so a nudge is what it becomes.
        assertEquals(0.56f, read.seeds.primary.lightness)
        assertEquals(0.5f, read.seeds.secondary.lightness)
    }

    @Test
    fun `nothing written means the wallpaper's own colours`() {
        assertNull(secaPaletteOf(null))
        assertNull(secaPaletteOf(""))
        assertNull(secaPaletteOf("   "))
    }

    @Test
    fun `a palette written by a later version is not guessed at`() {
        // Better the wallpaper's colours than a colour nobody chose.
        assertNull(secaPaletteOf("Sunrise"))
        assertNull(secaPaletteOf("mix:214"))
        assertNull(secaPaletteOf("mix:blue:0.8"))
        assertNull(secaPaletteOf("mix2;truncated"))
    }

    @Test
    fun `a hue past the wheel and a colour past full are brought back in`() {
        val read = secaPaletteOf("mix:9000:4.5")

        assertEquals(HUE_MAX, read?.baseHue)
        assertEquals(1f, read?.chroma)
    }

    @Test
    fun `a dial past its end is brought back in`() {
        val stored = mixed.copy(backgroundBrightness = 9f).stored()

        assertEquals(BRIGHTNESS_MAX, (secaPaletteOf(stored) as SecaCustomPalette).backgroundBrightness)
    }
}
