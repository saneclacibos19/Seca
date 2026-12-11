package com.seca.contacts

import android.app.Application
import android.content.ComponentName
import android.content.pm.PackageManager
import androidx.test.core.app.ApplicationProvider
import com.seca.core.suite.LauncherEntry
import com.seca.core.suite.SuiteOrderSync
import org.robolectric.Shadows.shadowOf
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Which launcher entry the app shows.
 *
 * Two names times twenty-four hues, and exactly one of them may be enabled: two enabled entries
 * are two icons on the home screen, and none is the app gone from it.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class LauncherEntryTest {

    private val context = ApplicationProvider.getApplicationContext<Application>()
    private val packageName = context.packageName

    private fun enabledEntries(): List<String> {
        val manager = context.packageManager
        val aliases = (0 until 24).flatMap { hue -> listOf(".LauncherSeca$hue", ".LauncherPlain$hue") }
        return aliases.filter { alias ->
            val component = ComponentName(packageName, packageName + alias)
            runCatching { manager.getComponentEnabledSetting(component) }
                .getOrNull() == PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        }
    }

    @Test
    fun `the palette's hue is the entry that is on show`() {
        LauncherEntry.applyHue(context, 210f)

        assertEquals(listOf(".LauncherSeca14"), enabledEntries())
    }

    @Test
    fun `a name change keeps the hue and leaves one entry on`() {
        LauncherEntry.applyHue(context, 210f)
        LauncherEntry.apply(context, plain = true)

        assertEquals(listOf(".LauncherPlain14"), enabledEntries())

        LauncherEntry.apply(context, plain = false)

        assertEquals(listOf(".LauncherSeca14"), enabledEntries())
    }

    @Test
    fun `the other two apps are told, so their icons change too`() {
        SuiteOrderSync.setLauncherHue(context, 210f)

        val hues = shadowOf(context).broadcastIntents
            .filter { it.action == "com.seca.suite.action.ORDER" && it.hasExtra("launcher_hue") }
            .map { it.getFloatExtra("launcher_hue", -1f) }

        // Both siblings, and only them: the app that changed does it to itself directly.
        assertEquals(listOf(210f, 210f), hues.sorted())
    }

    @Test
    fun `the same hue again says nothing`() {
        SuiteOrderSync.setLauncherHue(context, 210f)
        val after = shadowOf(context).broadcastIntents.size

        SuiteOrderSync.setLauncherHue(context, 210f)

        assertEquals(after, shadowOf(context).broadcastIntents.size)
    }

    @Test
    fun `another hue moves the entry rather than adding one`() {
        LauncherEntry.applyHue(context, 210f)
        LauncherEntry.applyHue(context, 30f)

        assertEquals(listOf(".LauncherSeca2"), enabledEntries())
    }
}
