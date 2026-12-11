package com.seca.core.design.component

import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.longClick
import com.seca.core.design.SecaAppIdentity
import com.seca.core.design.SecaCustomPalette
import com.seca.core.design.SecaPalette
import com.seca.core.design.SecaPaletteSpec
import com.seca.core.design.SecaSeed
import com.seca.core.design.SecaSeeds
import com.seca.core.design.SecaTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The whole row, as the settings drive it: mix a theme, save it, pick it, remove it.
 *
 * Every one of those ends in a new painter reading the palette it produced, which is where a
 * colour outside the ranges of `Color.hsl` made the app close.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w800dp-h1600dp")
class PaletteEditorFlowTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun show() {
        composeRule.setContent {
            var palette by remember { mutableStateOf<SecaPaletteSpec?>(SecaPalette.Ocean) }
            var mixed by remember { mutableStateOf(emptyList<SecaCustomPalette>()) }
            SecaTheme(SecaAppIdentity.Contacts, palette = palette) {
                SecaPaletteSection(
                    palette = palette,
                    mixed = mixed,
                    dynamic = palette == null,
                    onPick = { palette = it },
                    onKeep = { custom, index ->
                        mixed = if (index != null && index in mixed.indices) {
                            mixed.toMutableList().also { it[index] = custom }
                        } else {
                            mixed + custom
                        }
                        palette = custom
                    },
                    onDelete = { custom ->
                        mixed = mixed.filterNot { it == custom }
                        if (palette == custom) palette = null
                    },
                )
            }
        }
    }

    @Test
    fun `a theme is mixed, saved, picked and removed without closing the app`() {
        show()

        // Mix one, and keep it.
        composeRule.onNodeWithContentDescription("New theme").performClick()
        composeRule.onNodeWithText("Save").performClick()

        composeRule.onNodeWithText("Theme").assertExists()

        // Hold it, cross it out, and agree to remove it.
        composeRule.onNodeWithText("Theme").performTouchInput { longClick() }
        composeRule.onNodeWithContentDescription("Remove this palette?").performClick()
        composeRule.onNodeWithText("Remove").performClick()

        // Nothing of it is left, and the row is still there.
        assertEquals(0, composeRule.onAllNodesWithText("Theme").fetchSemanticsNodes().size)
        composeRule.onNodeWithText("Ocean").assertExists()
    }

    @Test
    fun `a theme made of any colour survives being saved`() {
        val odd = SecaCustomPalette(
            seeds = SecaSeeds(
                primary = SecaSeed(0f, 1f, 0.22f),
                secondary = SecaSeed(120f, 1f, 0.78f),
                tertiary = SecaSeed(240f, 0f, 0.5f),
                neutral1 = SecaSeed(0f, 0.12f, 0.5f),
                neutral2 = SecaSeed(0f, 0.24f, 0.5f),
            ),
            iconHue = 0f,
            accentChroma = 1.5f,
            backgroundChroma = 1.5f,
            backgroundBrightness = 1.5f,
        )

        composeRule.setContent {
            SecaTheme(SecaAppIdentity.Contacts, palette = odd) {
                SecaPaletteSection(
                    palette = odd,
                    mixed = listOf(odd),
                    dynamic = false,
                    onPick = {},
                    onKeep = { _, _ -> },
                    onDelete = {},
                )
            }
        }

        composeRule.onNodeWithText("Theme").assertExists()
    }
}
