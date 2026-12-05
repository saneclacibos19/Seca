package com.seca.phone.call

import android.app.KeyguardManager
import android.content.Context
import android.os.PowerManager
import androidx.core.content.edit

/** How a call arrives: the whole screen, or the notification alone while the phone is in use. */
enum class IncomingCallDisplay { FullScreen, HeadsUp }

/**
 * What the owner chose about the way an incoming call arrives.
 *
 * [FullScreen] is what a phone does out of the box, and what Seca did before there was a
 * choice: the call fills the screen, over the lock screen and over whatever app is open.
 * [HeadsUp] leaves the app in front of the owner alone and announces the call as a
 * notification at the top of the screen — the caller's name, their number, their photo and the
 * two buttons — and the same call screen opens when that notification is tapped.
 *
 * The choice is read wherever a call is announced (the notification and the in-call service),
 * so it is kept here rather than in the screen that writes it.
 */
class IncomingCallSettings(context: Context) {

    private val app = context.applicationContext
    private val prefs = app.getSharedPreferences("seca_incoming_calls", Context.MODE_PRIVATE)

    /** Stored by name rather than by number: an ordinal would change meaning if the enum grew. */
    var display: IncomingCallDisplay
        get() = prefs.getString(KEY_DISPLAY, null)
            ?.let { saved -> IncomingCallDisplay.entries.firstOrNull { it.name == saved } }
            ?: IncomingCallDisplay.FullScreen
        set(value) = prefs.edit { putString(KEY_DISPLAY, value.name) }

    /**
     * Whether this call is announced by the notification alone, right now.
     *
     * Only when the owner asked for it *and* the phone is in their hands. A locked or dark
     * phone is not showing an app that a call could interrupt, and it is the one place where a
     * notification cannot be answered without unlocking first: there the call still fills the
     * screen, as it does on any phone.
     */
    fun headsUpNow(): Boolean = display == IncomingCallDisplay.HeadsUp && !phoneLocked(app)

    private companion object {
        const val KEY_DISPLAY = "display"

        fun phoneLocked(context: Context): Boolean {
            val keyguard = context.getSystemService(KeyguardManager::class.java)
            val power = context.getSystemService(PowerManager::class.java)
            return keyguard?.isKeyguardLocked == true || power?.isInteractive == false
        }
    }
}
