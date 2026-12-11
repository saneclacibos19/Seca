package com.seca.core.design

/**
 * What a palette is, to the colour machinery: a base hue, and how colourful it is.
 *
 * The four named palettes were always only this. A palette the owner mixes is the same thing
 * with five colours of their own (#28), which [seeds] carries; everything downstream — the
 * lightnesses the contrast was checked at, the shape of the ladder — is untouched.
 */
interface SecaPaletteSpec {
    /** Where on the colour wheel, in degrees. */
    val baseHue: Float

    /** How much colour, from 0 for grey to 1 for as much as the scheme allows. */
    val chroma: Float

    /** The five colours a mixed palette is built from, and null for one of the four. */
    val seeds: SecaSeeds? get() = null

    /** The hue of the launcher icon, or null to take [baseHue]. */
    val iconHue: Float? get() = null
}

/**
 * One colour a palette is built from: where on the wheel, how much colour, and how light.
 *
 * [lightness] is the colour the owner picked, and it is what the accent is drawn at: what the
 * picker shows is what the app wears, rather than a shade of it. Null for the four named
 * palettes, whose accents sit on the ladder their contrast was checked at.
 *
 * The text on a colour is chosen from that colour's own brightness, so a vivid green gets the
 * one that can be read on it, and a pale one the other.
 */
data class SecaSeed(val hue: Float, val chroma: Float, val lightness: Float? = null)

/**
 * The five colours Material You builds a scheme from, and the owner may now pick themselves:
 * three accents and two neutrals. Each becomes a family of tones rather than one colour used
 * as it is, which is what keeps the text readable whatever is picked.
 */
data class SecaSeeds(
    val primary: SecaSeed,
    val secondary: SecaSeed,
    val tertiary: SecaSeed,
    val neutral1: SecaSeed,
    val neutral2: SecaSeed,
)

/**
 * A palette the owner mixed: five colours, a hue for the launcher icon, and three dials.
 *
 * [accentChroma] and [backgroundChroma] scale how colourful the accents and the backgrounds the
 * five colours give are; [backgroundBrightness] moves the backgrounds lighter or darker. The
 * dials multiply and never replace, so what was picked stays what is seen.
 */
data class SecaCustomPalette(
    override val seeds: SecaSeeds,
    override val iconHue: Float? = null,
    val accentChroma: Float = 1f,
    val backgroundChroma: Float = 1f,
    val backgroundBrightness: Float = 1f,
) : SecaPaletteSpec {
    override val baseHue: Float get() = seeds.primary.hue
    override val chroma: Float get() = seeds.primary.chroma
}

/** A palette mixed from one hue and one amount of colour: the shape this had before five seeds. */
fun SecaCustomPalette(primaryHue: Float, primaryChroma: Float): SecaCustomPalette =
    SecaCustomPalette(seeds = SecaSeeds(primaryHue, primaryChroma))

private fun SecaSeeds(primaryHue: Float, primaryChroma: Float) = SecaSeeds(
    primary = SecaSeed(primaryHue, primaryChroma),
    secondary = SecaSeed(primaryHue, primaryChroma),
    tertiary = SecaSeed(primaryHue, primaryChroma),
    neutral1 = SecaSeed(primaryHue, NEUTRAL_STARTING_CHROMA, STARTING_LIGHTNESS),
    neutral2 = SecaSeed(primaryHue, NEUTRAL_STARTING_CHROMA * 2, STARTING_LIGHTNESS),
)

/** Where a colour starts before it is picked: a mid tone, as a colour chart shows one. */
const val STARTING_LIGHTNESS: Float = 0.5f

/** The hue the launcher icon takes: one picked for it, or the palette's own. */
fun SecaPaletteSpec.launcherHue(): Float = iconHue ?: baseHue

/**
 * A palette as it is written down — one of the four by name, or a mixed one by its numbers.
 *
 * Kept as text because that is what travels between the three apps and into a backup, and
 * because a name is readable in both: `Ocean`, or
 * `mix3;-;1.0;1.0;1.0;214.0:0.8:0.5;…`.
 */
fun SecaPaletteSpec.stored(): String = when (this) {
    is SecaPalette -> name
    is SecaCustomPalette -> (
        listOf(
            iconHue?.toString() ?: NO_ICON_HUE,
            accentChroma.toString(),
            backgroundChroma.toString(),
            backgroundBrightness.toString(),
            seeds.primary.stored,
            seeds.secondary.stored,
            seeds.tertiary.stored,
            seeds.neutral1.stored,
            seeds.neutral2.stored,
        )
        ).joinToString(";", prefix = MIX_THREE)
    else -> "$MIX_ONE$baseHue:$chroma"
}

/**
 * Reads one back. Null for nothing written, which means the wallpaper's own colours.
 *
 * Anything unreadable — written by a later version, or truncated — also comes back null rather
 * than as a colour nobody chose.
 */
fun secaPaletteOf(stored: String?): SecaPaletteSpec? {
    val text = stored?.takeIf { it.isNotBlank() } ?: return null
    if (text.startsWith(MIX_THREE)) return readMixed(text.removePrefix(MIX_THREE), legacy = false)
    // Written when a colour's third number was a small shift of the ladder rather than its light.
    if (text.startsWith(MIX_TWO)) return readMixed(text.removePrefix(MIX_TWO), legacy = true)
    // Mixed before there were five colours, still on a phone or in a backup: one hue for all.
    if (text.startsWith(MIX_ONE)) {
        val parts = text.removePrefix(MIX_ONE).split(":")
        if (parts.size != 2) return null
        val hue = parts[0].toFloatOrNull()?.coerceIn(0f, HUE_MAX) ?: return null
        val chroma = parts[1].toFloatOrNull()?.coerceIn(0f, 1f) ?: return null
        return SecaCustomPalette(hue, chroma)
    }
    return SecaPalette.entries.firstOrNull { it.name == text }
}

private fun readMixed(text: String, legacy: Boolean): SecaCustomPalette? {
    val parts = text.split(";")
    if (parts.size != PARTS) return null
    fun seed(at: Int): SecaSeed? {
        // Two parts before colours could be moved lighter or darker, and three since.
        val colour = parts[at].split(":").takeIf { it.size == 2 || it.size == 3 } ?: return null
        return SecaSeed(
            hue = colour[0].toFloatOrNull()?.coerceIn(0f, HUE_MAX) ?: return null,
            chroma = colour[1].toFloatOrNull()?.coerceIn(0f, 1f) ?: return null,
            // What `mix2` wrote here was a small shift of the ladder, not a lightness of its own,
            // and `-` says the colour keeps the ladder the named palettes use.
            lightness = when (val value = colour.getOrNull(2)) {
                null, NO_LIGHTNESS -> null
                else -> value.toFloatOrNull()?.let {
                    (if (legacy) it + 0.5f else it).coerceIn(LIGHTNESS_MIN, LIGHTNESS_MAX)
                }
            },
        )
    }
    val icon = parts[0].takeIf { it != NO_ICON_HUE }?.toFloatOrNull()?.coerceIn(0f, HUE_MAX)
    return SecaCustomPalette(
        seeds = SecaSeeds(
            primary = seed(4) ?: return null,
            secondary = seed(5) ?: return null,
            tertiary = seed(6) ?: return null,
            neutral1 = seed(7) ?: return null,
            neutral2 = seed(8) ?: return null,
        ),
        iconHue = icon,
        accentChroma = parts[1].toFloatOrNull()?.coerceIn(0f, 1.5f) ?: return null,
        backgroundChroma = parts[2].toFloatOrNull()?.coerceIn(0f, 1f) ?: return null,
        backgroundBrightness = parts[3].toFloatOrNull()?.coerceIn(BRIGHTNESS_MIN, BRIGHTNESS_MAX) ?: return null,
    )
}

// `-` rather than a number for a colour that sits on the palette's own ladder: writing a number
// there would move a theme the owner never touched.
private val SecaSeed.stored: String get() = "$hue:$chroma:${lightness?.toString() ?: NO_LIGHTNESS}"

/** As many themes of one's own as the settings row holds: the tile that mixes another goes after them. */
const val MOST_MIXED = 6

/** As far round the wheel as a hue goes. */
const val HUE_MAX: Float = 360f

/** How far the background dial changes the tone: past these the text stops being readable. */
const val BRIGHTNESS_MIN: Float = 0.5f
const val BRIGHTNESS_MAX: Float = 1.5f

/** How light a colour of one's own may be, either way: outside this the text on it cannot be read. */
const val LIGHTNESS_MIN: Float = 0.22f
const val LIGHTNESS_MAX: Float = 0.78f

/** What a neutral starts as, before the background dials: a grey with a hint of the hue. */
const val NEUTRAL_STARTING_CHROMA: Float = 0.12f

private const val PARTS = 9
private const val NO_ICON_HUE = "-"
private const val NO_LIGHTNESS = "-"
private const val MIX_THREE = "mix3;"
private const val MIX_TWO = "mix2;"
private const val MIX_ONE = "mix:"
