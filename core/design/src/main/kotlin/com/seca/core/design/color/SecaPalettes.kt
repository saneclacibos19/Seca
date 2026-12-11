package com.seca.core.design.color

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.seca.core.design.SecaAppIdentity
import com.seca.core.design.SecaCustomPalette
import com.seca.core.design.SecaPaletteSpec
import com.seca.core.design.SecaSeed

/** How far the second and third colours of a named palette sit from the first. */
private const val STEP = 34f

/** One colour of one scheme, with what is written on it. */
private data class Accent(
    val primary: Color,
    val onPrimary: Color,
    val container: Color,
    val onContainer: Color,
)

/**
 * The accents a palette gives: the first colour, and the two steps that used to be per app.
 *
 * The three apps wear one accent now — the choice was "one colour for all three" — so nothing
 * here steps the hue per [SecaAppIdentity]. The two steps stay on the palette itself, so its
 * swatch still reads as a spectrum rather than as one flat colour.
 */
private fun accentSeeds(palette: SecaPaletteSpec): Triple<SecaSeed, SecaSeed, SecaSeed> {
    val seeds = palette.seeds
    if (seeds == null) {
        return Triple(
            SecaSeed(palette.baseHue, palette.chroma),
            SecaSeed((palette.baseHue + STEP) % 360f, palette.chroma),
            SecaSeed((palette.baseHue + STEP * 2) % 360f, palette.chroma),
        )
    }
    return Triple(seeds.primary, seeds.secondary, seeds.tertiary)
}

// Contrast: primary against onPrimary is tightest on green hues (Foret, 128 deg,
// near 5.0:1 against white at chroma 0.9). Re-check WCAG 4.5:1 after changing
// any chroma, lightness or base hue.
private fun lightAccent(seed: SecaSeed): Accent {
    val chosen = seed.lightness
    // A colour the owner picked is worn as it was picked: choosing a vivid green and getting a
    // pastel one is the thing this branch exists to prevent. The four named palettes keep the
    // ladder their contrast was checked at.
    if (chosen != null) {
        val main = hsl(seed.hue, seed.chroma, chosen)
        val container = hsl(seed.hue, seed.chroma * 0.45f, (chosen + 0.34f).coerceAtMost(0.92f))
        return Accent(main, readableOn(main), container, readableOn(container))
    }
    val s = 0.62f * seed.chroma
    return Accent(
        primary = hsl(seed.hue, s, 0.32f),
        onPrimary = Color.White,
        container = hsl(seed.hue, s * 0.7f, 0.88f),
        onContainer = hsl(seed.hue, s, 0.12f),
    )
}

/**
 * A colour from numbers that came out of storage or a slider.
 *
 * `Color.hsl` throws on a saturation or a lightness outside its ranges, and a palette is data
 * that travels between apps and out of backups: a number written by an older version is not a
 * reason for the app to close. Everything here is brought back into range instead.
 */
private fun hsl(hue: Float, saturation: Float, lightness: Float): Color =
    Color.hsl(hue.mod(360f), saturation.coerceIn(0f, 1f), lightness.coerceIn(0f, 1f))

/** What can be read on [background]: whichever of white and near-black contrasts more. */
private fun readableOn(background: Color): Color {
    val luminance = background.luminance()
    val white = (1.05f) / (luminance + 0.05f)
    val black = (luminance + 0.05f) / 0.05f
    return if (white >= black) Color.White else Color(0xFF1A1C1C)
}

private fun darkAccent(seed: SecaSeed): Accent {
    val chosen = seed.lightness
    // The same colour, lifted enough to be seen on a dark screen: a theme is picked once and
    // worn in both themes, and the one that cannot show it is the dark one.
    if (chosen != null) {
        val main = hsl(seed.hue, seed.chroma, (chosen + 0.22f).coerceIn(0.55f, 0.9f))
        val container = hsl(seed.hue, seed.chroma * 0.6f, (chosen - 0.14f).coerceIn(0.2f, 0.4f))
        return Accent(main, readableOn(main), container, readableOn(container))
    }
    val s = 0.55f * seed.chroma
    return Accent(
        primary = hsl(seed.hue, s, 0.72f),
        onPrimary = hsl(seed.hue, s, 0.14f),
        container = hsl(seed.hue, s, 0.28f),
        onContainer = hsl(seed.hue, s * 0.8f, 0.90f),
    )
}

// Shared neutral base — identical across palettes and apps, so the family
// reads as one system whatever accent the user picked.
private val SurfaceLight = Color(0xFFF7FAFA)
private val OnSurfaceLight = Color(0xFF191C1D)
private val SurfaceVariantLight = Color(0xFFDBE4E5)
private val OnSurfaceVariantLight = Color(0xFF3F4849)
private val OutlineLight = Color(0xFF6F7979)

private val SurfaceDark = Color(0xFF0E1414)
private val OnSurfaceDark = Color(0xFFE1E3E3)
private val SurfaceVariantDark = Color(0xFF3F4849)
private val OnSurfaceVariantDark = Color(0xFFBFC8C9)
private val OutlineDark = Color(0xFF899393)

// Surface-container ladder, outline variant and inverse surfaces for the shared
// neutral family. Left unset, Material fills them from its baseline purple:
// SecaSuiteBar is a NavigationBar, which paints with surfaceContainer, and it
// rendered #211F26 — a purple grey — under a teal page.
private val SurfaceContainerLowestLight = Color(0xFFFFFFFF)
private val SurfaceContainerLowLight = Color(0xFFF1F5F5)
private val SurfaceContainerLight = Color(0xFFEBF0F0)
private val SurfaceContainerHighLight = Color(0xFFE5EBEB)
private val SurfaceContainerHighestLight = Color(0xFFDFE5E5)
private val SurfaceDimLight = Color(0xFFD6DBDB)
private val OutlineVariantLight = Color(0xFFBFC8C9)
private val InverseSurfaceLight = Color(0xFF2B3131)
private val InverseOnSurfaceLight = Color(0xFFECF2F2)

private val SurfaceContainerLowestDark = Color(0xFF090F0F)
private val SurfaceContainerLowDark = Color(0xFF161D1D)
private val SurfaceContainerDark = Color(0xFF1A2121)
private val SurfaceContainerHighDark = Color(0xFF252B2B)
private val SurfaceContainerHighestDark = Color(0xFF2F3636)
private val SurfaceBrightDark = Color(0xFF343A3A)
private val OutlineVariantDark = Color(0xFF3F4849)
private val InverseSurfaceDark = Color(0xFFDEE4E4)
private val InverseOnSurfaceDark = Color(0xFF2B3131)

// Error stays red in every palette and every app: it must never read as an
// accent. Standard Material 3 error tones.
private val ErrorLight = Color(0xFFBA1A1A)
private val OnErrorLight = Color(0xFFFFFFFF)
private val ErrorContainerLight = Color(0xFFFFDAD6)
private val OnErrorContainerLight = Color(0xFF410002)
private val ErrorDark = Color(0xFFFFB4AB)
private val OnErrorDark = Color(0xFF690005)
private val ErrorContainerDark = Color(0xFF93000A)
private val OnErrorContainerDark = Color(0xFFFFDAD6)

/**
 * One of the neutral tones above, wearing the hue of a mixed palette's neutral seed.
 *
 * The tone itself never moves but for the background dial, and it stays inside the band the
 * contrast was checked in, so only the hue and the amount of colour follow the choice.
 */
private fun neutralOf(colour: Color, palette: SecaPaletteSpec, seed: SecaSeed?): Color {
    val custom = palette as? SecaCustomPalette ?: return colour
    if (seed == null) return colour
    val (_, saturation, lightness) = colour.hsl()
    return hsl(seed.hue, saturation, lightness)
}

/** Where a colour sits on the colour wheel, in degrees. */
fun Color.hue(): Float = hsl().first

/** The hue, saturation and lightness of a colour, which Compose can build but not take apart. */
internal fun Color.hsl(): Triple<Float, Float, Float> {
    val r = red
    val g = green
    val b = blue
    val high = maxOf(r, g, b)
    val low = minOf(r, g, b)
    val lightness = (high + low) / 2f
    val delta = high - low
    if (delta == 0f) return Triple(0f, 0f, lightness)
    val saturation = delta / (1f - kotlin.math.abs(2f * lightness - 1f))
    val hue = when (high) {
        r -> 60f * (((g - b) / delta) % 6f)
        g -> 60f * ((b - r) / delta + 2f)
        else -> 60f * ((r - g) / delta + 4f)
    }
    return Triple((hue + 360f) % 360f, saturation, lightness)
}

internal fun lightSchemeFor(palette: SecaPaletteSpec, identity: SecaAppIdentity): ColorScheme {
    val (primarySeed, secondarySeed, tertiarySeed) = accentSeeds(palette)
    val a = lightAccent(primarySeed)
    val b = lightAccent(secondarySeed)
    val c = lightAccent(tertiarySeed)
    fun one(colour: Color) = neutralOf(colour, palette, palette.seeds?.neutral1)
    fun two(colour: Color) = neutralOf(colour, palette, palette.seeds?.neutral2)
    return lightColorScheme(
        primary = a.primary,
        onPrimary = a.onPrimary,
        primaryContainer = a.container,
        onPrimaryContainer = a.onContainer,
        secondary = b.primary,
        onSecondary = b.onPrimary,
        secondaryContainer = b.container,
        onSecondaryContainer = b.onContainer,
        tertiary = c.primary,
        onTertiary = c.onPrimary,
        tertiaryContainer = c.container,
        onTertiaryContainer = c.onContainer,
        surface = one(SurfaceLight),
        onSurface = OnSurfaceLight,
        surfaceVariant = two(SurfaceVariantLight),
        onSurfaceVariant = two(OnSurfaceVariantLight),
        outline = two(OutlineLight),
        background = one(SurfaceLight),
        onBackground = OnSurfaceLight,
        surfaceContainerLowest = one(SurfaceContainerLowestLight),
        surfaceContainerLow = one(SurfaceContainerLowLight),
        surfaceContainer = one(SurfaceContainerLight),
        surfaceContainerHigh = one(SurfaceContainerHighLight),
        surfaceContainerHighest = one(SurfaceContainerHighestLight),
        surfaceDim = one(SurfaceDimLight),
        surfaceBright = one(SurfaceLight),
        outlineVariant = two(OutlineVariantLight),
        inverseSurface = one(InverseSurfaceLight),
        inverseOnSurface = one(InverseOnSurfaceLight),
        inversePrimary = darkAccent(primarySeed).primary,
        scrim = Color.Black,
        error = ErrorLight,
        onError = OnErrorLight,
        errorContainer = ErrorContainerLight,
        onErrorContainer = OnErrorContainerLight,
    )
}

internal fun darkSchemeFor(palette: SecaPaletteSpec, identity: SecaAppIdentity): ColorScheme {
    val (primarySeed, secondarySeed, tertiarySeed) = accentSeeds(palette)
    val a = darkAccent(primarySeed)
    val b = darkAccent(secondarySeed)
    val c = darkAccent(tertiarySeed)
    fun one(colour: Color) = neutralOf(colour, palette, palette.seeds?.neutral1)
    fun two(colour: Color) = neutralOf(colour, palette, palette.seeds?.neutral2)
    return darkColorScheme(
        primary = a.primary,
        onPrimary = a.onPrimary,
        primaryContainer = a.container,
        onPrimaryContainer = a.onContainer,
        secondary = b.primary,
        onSecondary = b.onPrimary,
        secondaryContainer = b.container,
        onSecondaryContainer = b.onContainer,
        tertiary = c.primary,
        onTertiary = c.onPrimary,
        tertiaryContainer = c.container,
        onTertiaryContainer = c.onContainer,
        surface = one(SurfaceDark),
        onSurface = OnSurfaceDark,
        surfaceVariant = two(SurfaceVariantDark),
        onSurfaceVariant = two(OnSurfaceVariantDark),
        outline = two(OutlineDark),
        background = one(SurfaceDark),
        onBackground = OnSurfaceDark,
        surfaceContainerLowest = one(SurfaceContainerLowestDark),
        surfaceContainerLow = one(SurfaceContainerLowDark),
        surfaceContainer = one(SurfaceContainerDark),
        surfaceContainerHigh = one(SurfaceContainerHighDark),
        surfaceContainerHighest = one(SurfaceContainerHighestDark),
        surfaceDim = one(SurfaceDark),
        surfaceBright = one(SurfaceBrightDark),
        outlineVariant = two(OutlineVariantDark),
        inverseSurface = one(InverseSurfaceDark),
        inverseOnSurface = one(InverseOnSurfaceDark),
        inversePrimary = lightAccent(primarySeed).primary,
        scrim = Color.Black,
        error = ErrorDark,
        onError = OnErrorDark,
        errorContainer = ErrorContainerDark,
        onErrorContainer = OnErrorContainerDark,
    )
}
