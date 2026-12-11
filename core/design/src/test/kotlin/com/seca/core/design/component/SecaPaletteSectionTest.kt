package com.seca.core.design.component

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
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
 * The row of palettes and the way one of the owner's own is removed.
 *
 * The four named ones are always there, so the row is only worth anything if the ones that were
 * mixed are, if a sixth still offers the tile that mixes another, and if holding one leaves it
 * removable while the named ones stay untouchable.
 */
@RunWith(RobolectricTestRunner::class)
// A wide enough screen that the whole row is composed: a LazyRow only lays out what it shows.
@Config(sdk = [35], qualifiers = "w800dp-h1000dp")
class SecaPaletteSectionTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val mixed = SecaCustomPalette(
        seeds = SecaSeeds(
            primary = SecaSeed(214f, 0.9f),
            secondary = SecaSeed(128f, 0.8f),
            tertiary = SecaSeed(322f, 0.7f),
            neutral1 = SecaSeed(200f, 0.12f),
            neutral2 = SecaSeed(160f, 0.24f),
        ),
    )

    private fun show(
        palette: SecaPaletteSpec? = SecaPalette.Ocean,
        mixed: List<SecaCustomPalette> = emptyList(),
        kept: MutableList<SecaCustomPalette> = mutableListOf(),
        deleted: MutableList<SecaCustomPalette> = mutableListOf(),
    ) {
        composeRule.setContent {
            SecaTheme(SecaAppIdentity.Contacts) {
                SecaPaletteSection(
                    palette = palette,
                    mixed = mixed,
                    dynamic = palette == null,
                    onPick = {},
                    onKeep = { custom, _ -> kept += custom },
                    onDelete = { deleted += it },
                )
            }
        }
    }

    @Test
    fun `the four named palettes are there, and a tile that starts another`() {
        show()

        composeRule.onNodeWithText("Ocean").assertIsDisplayed()
        composeRule.onNodeWithText("Forest").assertIsDisplayed()
        composeRule.onNodeWithText("Dusk").assertIsDisplayed()
        composeRule.onNodeWithText("Slate").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("New theme").assertIsDisplayed()
    }

    @Test
    fun `a palette that was mixed sits in the row`() {
        show(mixed = listOf(mixed))

        composeRule.onNodeWithText("Theme").assertIsDisplayed()
    }

    @Test
    fun `six of them leave no tile to mix another`() {
        show(mixed = List(6) { mixed })

        assertEquals(0, composeRule.onAllNodesWithContentDescription("New theme").fetchSemanticsNodes().size)
    }

    @Test
    fun `holding a mixed palette offers to remove it`() {
        show(mixed = listOf(mixed))

        composeRule.onNodeWithText("Theme").performTouchInput { longClick() }

        composeRule.onNodeWithContentDescription("Remove this palette?").assertIsDisplayed()
    }

    @Test
    fun `the editor says what each colour is called, and opens it for a change`() {
        val custom = mixed
        composeRule.setContent {
            SecaTheme(SecaAppIdentity.Contacts) { Fields(custom) {} }
        }

        // Six rows, each naming the colour it holds: 210 is the cyan of the set.
        composeRule.onNodeWithText("First colour").assertIsDisplayed()
        composeRule.onAllNodesWithText("Cyan").fetchSemanticsNodes().let { assertEquals(2, it.size) }

        composeRule.onNodeWithText("First colour").performClick()

        composeRule.onNodeWithText("Saturation").assertIsDisplayed()
        composeRule.onNodeWithText("Brightness").assertIsDisplayed()
    }

    @Test
    fun `holding a named palette offers nothing, it is not the owner's to lose`() {
        show()

        composeRule.onNodeWithText("Ocean").performTouchInput { longClick() }

        assertEquals(0, composeRule.onAllNodesWithContentDescription("Remove this palette?").fetchSemanticsNodes().size)
    }
}
