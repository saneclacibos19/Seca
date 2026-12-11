package com.seca.contacts

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.seca.core.design.SecaCustomPalette
import com.seca.core.design.secaPaletteOf
import com.seca.core.design.SecaSeed
import com.seca.core.design.SecaSeeds
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Applying and removing a theme of one's own, which is where the app used to close. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ThemeApplyTest {

    private val theme = SecaCustomPalette(
        seeds = SecaSeeds(
            primary = SecaSeed(210f, 0.9f, 0.45f),
            secondary = SecaSeed(150f, 0.9f, 0.5f),
            tertiary = SecaSeed(280f, 0.9f, 0.55f),
            neutral1 = SecaSeed(210f, 0.12f, 0.5f),
            neutral2 = SecaSeed(210f, 0.24f, 0.5f),
        ),
    )

    @Test
    fun `a theme saved by an older version can be removed too`() {
        // What beta15 wrote for a mixed palette: two numbers, before colours had a light of
        // their own. It reads back in the new form, so it must be compared as a palette.
        val context = ApplicationProvider.getApplicationContext<Application>()
        val store = ProfileStore(context)
        store.setMixed(listOf("mix:214:0.8"))
        val legacyPalette = secaPaletteOf("mix:214:0.8")
        store.setPalette(legacyPalette)
        val viewModel = ContactsViewModel(context)
        // setPalette refreshes the settings the view model holds, which is what the row draws.
        viewModel.setPalette(legacyPalette)

        val legacy = viewModel.ui.value.mixed.single()
        viewModel.deleteMixed(legacy)

        assertEquals(0, viewModel.ui.value.mixed.size)
        assertEquals(null, viewModel.ui.value.palette)
    }

    @Test
    fun `a theme can be kept, applied and removed`() {
        val viewModel = ContactsViewModel(ApplicationProvider.getApplicationContext<Application>())

        viewModel.saveMixed(theme, null)
        assertEquals(listOf(theme), viewModel.ui.value.mixed)
        assertEquals(theme, viewModel.ui.value.palette)

        viewModel.deleteMixed(theme)
        assertEquals(emptyList<SecaCustomPalette>(), viewModel.ui.value.mixed)
        assertEquals(null, viewModel.ui.value.palette)
    }
}
