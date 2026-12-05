package com.seca.phone.call

import android.app.Application
import android.app.KeyguardManager
import android.os.PowerManager
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * The choice between a call that fills the screen and a call that only says it is there.
 *
 * Three things can go wrong with a setting like this and none of them is visible in code
 * review: the full screen stops being what a fresh install does, the choice is forgotten when
 * the app is, and the notification is used on a locked phone, where it cannot be answered
 * without unlocking first.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class IncomingCallDisplayTest {

    private val context = ApplicationProvider.getApplicationContext<Application>()

    @Test
    fun `the call fills the screen until the owner says otherwise`() {
        assertEquals(IncomingCallDisplay.FullScreen, IncomingCallSettings(context).display)
        assertFalse(IncomingCallSettings(context).headsUpNow())
    }

    @Test
    fun `the choice outlives the process that made it`() {
        IncomingCallSettings(context).display = IncomingCallDisplay.HeadsUp
        // A fresh instance reads what the preferences hold, as the next launch does.
        assertEquals(IncomingCallDisplay.HeadsUp, IncomingCallSettings(context).display)
        assertTrue(IncomingCallSettings(context).headsUpNow())

        IncomingCallSettings(context).display = IncomingCallDisplay.FullScreen
        assertEquals(IncomingCallDisplay.FullScreen, IncomingCallSettings(context).display)
    }

    @Test
    fun `a locked phone is shown the call, not a notification about it`() {
        val settings = IncomingCallSettings(context)
        settings.display = IncomingCallDisplay.HeadsUp
        assertTrue(settings.headsUpNow())

        shadowOf(context.getSystemService(KeyguardManager::class.java)).setKeyguardLocked(true)
        assertFalse("a locked screen has no app to stay in", settings.headsUpNow())
    }

    @Test
    fun `a dark screen is treated as a locked one`() {
        val settings = IncomingCallSettings(context)
        settings.display = IncomingCallDisplay.HeadsUp

        shadowOf(context.getSystemService(PowerManager::class.java)).setIsInteractive(false)
        assertFalse("nobody is looking at the screen, so there is nothing to leave alone", settings.headsUpNow())
    }
}
