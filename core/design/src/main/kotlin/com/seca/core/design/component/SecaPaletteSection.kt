package com.seca.core.design.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.seca.core.design.HUE_MAX
import com.seca.core.design.NEUTRAL_STARTING_CHROMA
import com.seca.core.design.R
import com.seca.core.design.SecaCustomPalette
import com.seca.core.design.SecaIcons
import com.seca.core.design.SecaPalette
import com.seca.core.design.SecaPaletteSpec
import com.seca.core.design.SecaSeed
import com.seca.core.design.SecaSeeds
import com.seca.core.design.LIGHTNESS_MAX
import com.seca.core.design.LIGHTNESS_MIN
import com.seca.core.design.STARTING_LIGHTNESS
import com.seca.core.design.icon
import com.seca.core.design.identityOf

/**
 * The row of Seca palettes, with its heading, and the editor of the ones the owner mixes.
 *
 * One composable rather than three copies: Seca Contacts had the heading and the icon while the
 * other two drew four bare circles — the same setting looking like two different things. Copies
 * drift; a shared one cannot.
 *
 * The row scrolls: four named palettes, then as many as six of the owner's own, then a tile with
 * three dots that mixes another (#28). A mixed one is made of the five colours Material You has,
 * the hue of the launcher icon, and three dials, all in the editor below.
 *
 * Holding a mixed palette reveals a cross over it, and the cross asks before it deletes. The four
 * named ones are not the owner's to lose, so they carry no cross at all.
 */
@Composable
fun SecaPaletteSection(
    palette: SecaPaletteSpec?,
    mixed: List<SecaCustomPalette>,
    dynamic: Boolean,
    onPick: (SecaPaletteSpec?) -> Unit,
    onKeep: (SecaCustomPalette, Int?) -> Unit,
    onDelete: (SecaCustomPalette) -> Unit,
    modifier: Modifier = Modifier,
) {
    // Which mixed palette wears the cross, which one is being deleted, which one is being mixed.
    var crossed by remember { mutableStateOf<Int?>(null) }
    var deleting by remember { mutableStateOf<Int?>(null) }
    var editing by remember { mutableStateOf<Editing?>(null) }

    Column(modifier.padding(top = 16.dp, bottom = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 16.dp)) {
            IconBadge(SecaIcons.Palette)
            Column(
                Modifier
                    .weight(1f)
                    .padding(start = 16.dp),
            ) {
                Text(
                    text = stringResource(R.string.seca_palette),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = stringResource(
                        if (dynamic) R.string.seca_palette_hint_dynamic else R.string.seca_palette_hint_on,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        ) {
            items(SecaPalette.entries.size) { index ->
                val entry = SecaPalette.entries[index]
                SecaPaletteSwatch(
                    palette = entry,
                    selected = palette == entry,
                    onClick = {
                        crossed = null
                        onPick(entry)
                    },
                )
            }
            itemsIndexed(mixed) { index, custom ->
                SecaPaletteSwatch(
                    palette = custom,
                    selected = palette == custom,
                    label = stringResource(
                        if (mixed.size == 1) R.string.design_palette_mine else R.string.design_palette_mine_number,
                        index + 1,
                    ),
                    onClick = {
                        when {
                            // The cross is up and it was not the cross: put it away, do not pick.
                            crossed != null -> crossed = null
                            // Already picked: a second tap is how it is changed.
                            palette == custom -> editing = Editing(index, custom)
                            else -> onPick(custom)
                        }
                    },
                    onLongClick = { crossed = if (crossed == index) null else index },
                    onDelete = if (crossed == index) ({ deleting = index }) else null,
                )
            }
            if (mixed.size < MOST_MIXED) {
                item {
                    AddSwatch(onClick = { editing = Editing(null, palette as? SecaCustomPalette ?: startingPalette()) })
                }
            }
        }
    }

    deleting?.let { index ->
        SecaDialog(
            onDismiss = {
                deleting = null
                crossed = null
            },
            title = stringResource(R.string.design_palette_delete_title),
            message = stringResource(R.string.design_palette_delete_body),
            confirmLabel = stringResource(R.string.design_palette_delete),
            dismissLabel = stringResource(R.string.design_cancel),
            destructive = true,
            onConfirm = {
                mixed.getOrNull(index)?.let(onDelete)
                deleting = null
                crossed = null
            },
        )
    }
    editing?.let { target ->
        PaletteEditor(
            start = target.palette,
            onDismiss = { editing = null },
            onKeep = {
                onKeep(it, target.index)
                editing = null
            },
        )
    }
}

/** What the editor opens on: one of the mixed palettes, or a new one built on this. */
private class Editing(val index: Int?, val palette: SecaCustomPalette)

/** The tile that mixes another: three dots, because a word did not fit the row. */
@Composable
private fun AddSwatch(onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(72.dp)
            .clickable(onClick = onClick),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHighest),
        ) {
            Icon(
                SecaIcons.MoreVert,
                contentDescription = stringResource(R.string.design_palette_add),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

/**
 * The editor, in a dialog: what a theme is made of lives in [Fields], which is drawn apart from
 * it so a screenshot can be taken of it — a dialog is a window of its own.
 */
@Composable
private fun PaletteEditor(
    start: SecaCustomPalette,
    onDismiss: () -> Unit,
    onKeep: (SecaCustomPalette) -> Unit,
) {
    var palette by remember { mutableStateOf(start) }
    SecaDialog(
        onDismiss = onDismiss,
        title = stringResource(R.string.design_palette_mine),
        confirmLabel = stringResource(R.string.design_palette_save),
        dismissLabel = stringResource(R.string.design_cancel),
        onConfirm = { onKeep(palette) },
        content = { Fields(palette) { palette = it.withNeutrals() } },
    )
}

/**
 * Mixing a theme: six rows, and a choice inside each one.
 *
 * A row says what it is, shows the colour it has, and names it; tapping opens the choice. The
 * icon's choice is the set of icon colours the launcher can actually show, each drawn as the icon
 * itself would be. The other five are a colour picker: a hue, how much colour, and how light,
 * each one's own, which is where the brightness of a theme lives now that there is no dial for
 * all of them.
 */
@Composable
internal fun Fields(palette: SecaCustomPalette, onChange: (SecaCustomPalette) -> Unit) {
    var picking by remember { mutableStateOf<Which?>(null) }
    Column(Modifier.fillMaxWidth()) {
        Which.entries.forEach { which ->
            val seed = palette.seedOf(which)
            SettingRow(
                label = which.label,
                name = stringResource(colourNameOf(seed.hue)),
                onClick = { picking = which },
                leading = {
                    if (which == Which.Icon) {
                        IconColour(seed.hue, Modifier.size(ROW_SWATCH))
                    } else {
                        Box(Modifier.size(ROW_SWATCH).clip(CircleShape).background(shadeOf(seed)))
                    }
                },
            )
        }
    }
    picking?.let { which ->
        if (which == Which.Icon) {
            IconColours(
                chosen = palette.seedOf(Which.Icon).hue,
                onDismiss = { picking = null },
                onKeep = {
                    onChange(palette.withSeed(Which.Icon, palette.seedOf(Which.Icon).copy(hue = it)))
                    picking = null
                },
            )
        } else {
            ColourEditor(
                label = which.label,
                start = palette.seedOf(which),
                onDismiss = { picking = null },
                onKeep = {
                    onChange(palette.withSeed(which, it))
                    picking = null
                },
            )
        }
    }
}

/** One setting of one colour: where on the wheel, how much colour, how light. */
@Composable
private fun DialRow(
    label: Int,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit,
    track: (@Composable () -> Unit)? = null,
) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(label),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(LABEL_WIDTH),
        )
        if (track == null) {
            Slider(value = value, onValueChange = onChange, valueRange = range, modifier = Modifier.weight(1f))
        } else {
            Slider(
                value = value,
                onValueChange = onChange,
                valueRange = range,
                track = { GradientTrack(track) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

/** A track painted with the run of colours the thumb moves through. */
@Composable
private fun GradientTrack(brush: @Composable () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(RoundedCornerShape(6.dp)),
        ) { brush() }
    }
}

/** The colour wheel as a gradient. */
private val HueTrack: @Composable () -> Unit = {
    Box(
        Modifier
            .fillMaxWidth()
            .height(12.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(0f, 60f, 120f, 180f, 240f, 300f, 360f).map { Color.hsl(it, 0.8f, 0.5f) },
                ),
            ),
    )
}

/** From grey to the colour itself, at the hue it currently has. */
@Composable
private fun SaturationTrack(hue: Float) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(12.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(Color.hsl(hue, 0f, 0.5f), Color.hsl(hue, 1f, 0.5f)),
                ),
            ),
    )
}

/** From the darker end of the band to the lighter one. */
@Composable
private fun BrightnessTrack(hue: Float, chroma: Float) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(12.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(
                        Color.hsl(hue, chroma, LIGHTNESS_MIN),
                        Color.hsl(hue, chroma, (LIGHTNESS_MIN + LIGHTNESS_MAX) / 2f),
                        Color.hsl(hue, chroma, LIGHTNESS_MAX),
                    ),
                ),
            ),
    )
}

/** One row of the theme editor: what it is, the colour it has, what that colour is called. */
@Composable
private fun SettingRow(
    label: Int,
    name: String,
    onClick: () -> Unit,
    leading: @Composable () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
    ) {
        leading()
        Text(
            text = stringResource(label),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp),
        )
        Text(
            text = name,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/**
 * The colours the launcher icon can take, as the icon would look, and what each is called.
 *
 * Only these twenty-four exist: the launcher draws the icon from the APK before the app runs, so
 * a colour outside the set would be a colour the home screen could not show.
 */
@Composable
private fun IconColours(chosen: Float, onDismiss: () -> Unit, onKeep: (Float) -> Unit) {
    var hue by remember { mutableStateOf(hueOfIcon(chosen)) }
    SecaDialog(
        onDismiss = onDismiss,
        title = stringResource(R.string.design_palette_icon),
        confirmLabel = stringResource(R.string.design_palette_save),
        dismissLabel = stringResource(R.string.design_cancel),
        wide = true,
        onConfirm = { onKeep(hue) },
        content = { IconFields(hue) { hue = it } },
    )
}

/** The launcher colours themselves, in a column: what a screenshot can be taken of. */
@Composable
internal fun IconFields(chosen: Float, onPick: (Float) -> Unit) {
            Column(
                Modifier
                    .heightIn(max = 360.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                repeat(ICON_COLOURS) { index ->
                    val colour = index * (360f / ICON_COLOURS)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(selected = chosen == colour, role = Role.RadioButton) { onPick(colour) }
                            .padding(vertical = 8.dp),
                    ) {
                        IconColour(colour, Modifier.size(ROW_SWATCH))
                        Text(
                            text = stringResource(colourNameOf(colour)),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 12.dp),
                        )
                        if (chosen == colour) {
                            Icon(SecaIcons.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
}

/**
 * One colour, with its own hue, amount of colour and brightness.
 *
 * The brightness moves that one colour's family and stays inside the band the text on it was
 * checked against: a theme may be made quieter or deeper, not unreadable.
 */
@Composable
private fun ColourEditor(label: Int, start: SecaSeed, onDismiss: () -> Unit, onKeep: (SecaSeed) -> Unit) {
    var colour by remember { mutableStateOf(start) }
    SecaDialog(
        onDismiss = onDismiss,
        title = stringResource(label),
        confirmLabel = stringResource(R.string.design_palette_save),
        dismissLabel = stringResource(R.string.design_cancel),
        wide = true,
        onConfirm = { onKeep(colour) },
        content = { ColourFields(colour) { colour = it } },
    )
}

/** One colour's three settings, drawn apart from the dialog that holds them. */
@Composable
internal fun ColourFields(colour: SecaSeed, onChange: (SecaSeed) -> Unit) {
            Column(Modifier.fillMaxWidth()) {
                Box(
                    Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(shadeOf(colour)),
                )
                DialRow(
                    label = R.string.design_palette_hue,
                    value = colour.hue,
                    range = 0f..HUE_MAX,
                    // The wheel itself under the thumb: where a colour is, is easier to aim at
                    // than a bare line that says nothing about what is being moved.
                    track = HueTrack,
                    onChange = { onChange(colour.copy(hue = it)) },
                )
                DialRow(
                    label = R.string.design_palette_saturation,
                    value = colour.chroma,
                    range = 0f..1f,
                    track = { SaturationTrack(colour.hue) },
                    onChange = { onChange(colour.copy(chroma = it)) },
                )
                DialRow(
                    label = R.string.design_palette_brightness,
                    value = colour.lightness ?: STARTING_LIGHTNESS,
                    range = LIGHTNESS_MIN..LIGHTNESS_MAX,
                    track = { BrightnessTrack(colour.hue, colour.chroma) },
                    onChange = { onChange(colour.copy(lightness = it)) },
                )
            }
}

/** The two neutrals follow the first colour: they tint the surfaces, and nobody picks them. */
private fun SecaCustomPalette.withNeutrals() = copy(
    seeds = seeds.copy(
        neutral1 = SecaSeed(seeds.primary.hue, NEUTRAL_STARTING_CHROMA, STARTING_LIGHTNESS),
        neutral2 = SecaSeed(seeds.primary.hue, NEUTRAL_STARTING_CHROMA * 2, STARTING_LIGHTNESS),
    ),
)

/** One row of the editor, and which colour it stands for. */
private enum class Which(val label: Int) {
    Icon(R.string.design_palette_icon),
    Primary(R.string.design_palette_primary),
    Secondary(R.string.design_palette_secondary),
    Tertiary(R.string.design_palette_tertiary),
}

private fun SecaCustomPalette.seedOf(which: Which): SecaSeed = when (which) {
    // The icon is one flat colour rather than a family, so its "seed" is the colour itself.
    Which.Icon -> SecaSeed(iconHue ?: baseHue, ICON_CHROMA)
    Which.Primary -> seeds.primary
    Which.Secondary -> seeds.secondary
    Which.Tertiary -> seeds.tertiary
}

private fun SecaCustomPalette.withSeed(which: Which, seed: SecaSeed): SecaCustomPalette = when (which) {
    Which.Icon -> copy(iconHue = seed.hue)
    Which.Primary -> copy(seeds = seeds.copy(primary = seed))
    Which.Secondary -> copy(seeds = seeds.copy(secondary = seed))
    Which.Tertiary -> copy(seeds = seeds.copy(tertiary = seed))
}

/** The colour a seed will be worn as, drawn as it is: the chip is the accent, not a shade of it. */
private fun shadeOf(seed: SecaSeed): Color =
    Color.hsl(seed.hue, seed.chroma, seed.lightness ?: STARTING_LIGHTNESS)

/** The launcher icon's colour, drawn the way the icon on the home screen is. */
@Composable
private fun IconColour(hue: Float, modifier: Modifier = Modifier) {
    val glyph = identityOf(LocalContext.current)?.icon ?: SecaIcons.Palette
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.clip(CircleShape).background(Color.hsl(hue, ICON_CHROMA, ICON_LIGHTNESS)),
    ) {
        Icon(
            imageVector = glyph,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(18.dp),
        )
    }
}

/** The icon colour nearest a hue: the launcher has to be handed one of these. */
private fun hueOfIcon(hue: Float): Float {
    val step = 360f / ICON_COLOURS
    return ((hue.mod(360f) + step / 2) / step).toInt().mod(ICON_COLOURS) * step
}

/** What a hue is called: twenty-four names, one every fifteen degrees, as the icons are. */
private fun colourNameOf(hue: Float): Int {
    val index = ((hue.mod(360f) / (360f / COLOUR_NAMES.size)).toInt()).mod(COLOUR_NAMES.size)
    return COLOUR_NAMES[index]
}

private val COLOUR_NAMES = intArrayOf(
    R.string.design_colour_red,
    R.string.design_colour_vermilion,
    R.string.design_colour_orange,
    R.string.design_colour_amber,
    R.string.design_colour_yellow,
    R.string.design_colour_chartreuse,
    R.string.design_colour_lime,
    R.string.design_colour_fern,
    R.string.design_colour_green,
    R.string.design_colour_emerald,
    R.string.design_colour_spring,
    R.string.design_colour_jade,
    R.string.design_colour_teal,
    R.string.design_colour_turquoise,
    R.string.design_colour_cyan,
    R.string.design_colour_cerulean,
    R.string.design_colour_blue,
    R.string.design_colour_indigo,
    R.string.design_colour_violet,
    R.string.design_colour_purple,
    R.string.design_colour_magenta,
    R.string.design_colour_fuchsia,
    R.string.design_colour_rose,
    R.string.design_colour_crimson,
)

/** Where a new theme starts: a plain blue, fully coloured. */
private fun startingPalette(): SecaCustomPalette = SecaCustomPalette(
    SecaSeeds(
        primary = SecaSeed(210f, 0.9f, 0.45f),
        secondary = SecaSeed(150f, 0.9f, 0.5f),
        tertiary = SecaSeed(280f, 0.9f, 0.55f),
        neutral1 = SecaSeed(210f, NEUTRAL_STARTING_CHROMA, STARTING_LIGHTNESS),
        neutral2 = SecaSeed(210f, NEUTRAL_STARTING_CHROMA * 2, STARTING_LIGHTNESS),
    ),
)

/** As many themes of the owner's own as the row holds. */
private const val MOST_MIXED = 6

/** How many launcher colours exist, and how colourful and light the icon is drawn. */
private const val ICON_COLOURS = 24
private const val ICON_CHROMA = 0.55f
private const val ICON_LIGHTNESS = 0.33f

private val ROW_SWATCH = 32.dp

/** Wide enough for the longest name a control can have, in any of the nine languages. */
private val LABEL_WIDTH = 128.dp
