package com.seca.core.design.component

import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.longClick
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.unit.dp
import com.seca.core.design.SecaAppIdentity
import com.seca.core.design.SecaCustomPalette
import com.seca.core.design.SecaPalette
import com.seca.core.design.SecaSeed
import com.seca.core.design.SecaSeeds
import com.seca.core.design.SecaTheme
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Draws the palette row and its editor, to look at them. Skipped unless SECA_SCREENSHOTS names
 * the folder to write the images to.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h914dp-xxhdpi")
class PaletteScreenshotsTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val folder: File? = System.getenv("SECA_SCREENSHOTS")?.let(::File)

    private val mixed = listOf(
        SecaCustomPalette(
            seeds = SecaSeeds(
                primary = SecaSeed(210f, 0.9f),
                secondary = SecaSeed(120f, 0.9f),
                tertiary = SecaSeed(300f, 0.9f),
                neutral1 = SecaSeed(210f, 0.12f),
                neutral2 = SecaSeed(210f, 0.24f),
            ),
            iconHue = 210f,
        ),
        SecaCustomPalette(
            seeds = SecaSeeds(
                primary = SecaSeed(330f, 0.9f),
                secondary = SecaSeed(30f, 0.9f),
                tertiary = SecaSeed(60f, 0.9f),
                neutral1 = SecaSeed(330f, 0.12f),
                neutral2 = SecaSeed(330f, 0.24f),
            ),
            iconHue = 330f,
        ),
    )

    private fun show() {
        composeRule.setContent {
            SecaTheme(identity = SecaAppIdentity.Contacts, palette = SecaPalette.Ocean, darkTheme = false) {
                SecaPaletteSection(
                    palette = SecaPalette.Ocean,
                    mixed = mixed,
                    dynamic = false,
                    onPick = {},
                    onKeep = { _, _ -> },
                    onDelete = {},
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        }
        composeRule.waitForIdle()
    }

    @Test
    fun row() {
        assumeTrue("SECA_SCREENSHOTS names no folder", folder != null)
        show()
        shoot("palette-row")
    }

    @Test
    fun editor() {
        assumeTrue("SECA_SCREENSHOTS names no folder", folder != null)
        // The fields rather than the dialog: a dialog is a window of its own, and a window
        // cannot be captured together with the screen it sits on.
        composeRule.setContent {
            SecaTheme(identity = SecaAppIdentity.Contacts, palette = SecaPalette.Ocean, darkTheme = false) {
                Surface(color = MaterialTheme.colorScheme.surfaceContainerHigh) {
                    Fields(mixed.first()) {}
                }
            }
        }
        composeRule.waitForIdle()
        shoot("palette-editor")
    }

    @Test
    fun picker() {
        assumeTrue("SECA_SCREENSHOTS names no folder", folder != null)
        composeRule.setContent {
            SecaTheme(identity = SecaAppIdentity.Contacts, palette = SecaPalette.Ocean, darkTheme = false) {
                Surface(color = MaterialTheme.colorScheme.surfaceContainerHigh) {
                    ColourFields(mixed.first().seeds.primary) {}
                }
            }
        }
        composeRule.waitForIdle()
        shoot("palette-picker")
    }

    @Test
    fun icons() {
        assumeTrue("SECA_SCREENSHOTS names no folder", folder != null)
        composeRule.setContent {
            SecaTheme(identity = SecaAppIdentity.Contacts, palette = SecaPalette.Ocean, darkTheme = false) {
                Surface(color = MaterialTheme.colorScheme.surfaceContainerHigh) {
                    IconFields(210f) {}
                }
            }
        }
        composeRule.waitForIdle()
        shoot("palette-icons")
    }

    @Test
    fun cross() {
        assumeTrue("SECA_SCREENSHOTS names no folder", folder != null)
        show()
        composeRule.onNodeWithText("Theme 1").performTouchInput { longClick() }
        composeRule.waitForIdle()
        shoot("palette-cross")
    }

    private fun shoot(name: String) {
        // A dialog is a root of its own, drawn after the screen: the last one is what to shoot.
        val roots = composeRule.onAllNodes(isRoot())
        val bitmap = roots[roots.fetchSemanticsNodes().size - 1].captureToImage().asAndroidBitmap()
        val file = File(folder, "$name.png")
        file.parentFile?.mkdirs()
        file.outputStream().use { bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
    }
}
